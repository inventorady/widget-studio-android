package com.m3widgetstudio.app.data.system

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.m3widgetstudio.app.domain.model.DailyForecastItem
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Locale
import javax.net.ssl.SSLException

class WeatherApiService(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    suspend fun fetchWeather(city: String, useGps: Boolean): WeatherSnapshot = withContext(Dispatchers.IO) {
        try {
            val cleanCity = sanitizeCity(city)
            if (city.isNotBlank() && cleanCity.isEmpty()) {
                return@withContext WeatherSnapshot.Error("Enter a valid city name.")
            }

            val coords: Triple<Double, Double, String>? = when {
                useGps && hasLocationPermission() -> {
                    val loc = lastKnownLocation()
                    if (loc != null) {
                        val name = reverseGeocode(loc.latitude, loc.longitude) ?: "Current Location"
                        Triple(loc.latitude, loc.longitude, name)
                    } else if (cleanCity.isNotEmpty()) {
                        geocodeCity(cleanCity)
                    } else null
                }
                cleanCity.isNotEmpty() -> geocodeCity(cleanCity)
                else -> null
            }

            if (coords == null) {
                return@withContext if (cleanCity.isEmpty() && !hasLocationPermission()) {
                    WeatherSnapshot.Unconfigured
                } else if (cleanCity.isNotEmpty()) {
                    WeatherSnapshot.Error("City \"$cleanCity\" not found.")
                } else {
                    WeatherSnapshot.Error("GPS location unavailable. Enter a city.")
                }
            }

            val (lat, lon, label) = coords
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m" +
                "&hourly=temperature_2m,weather_code&forecast_hours=8" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset&timezone=auto&forecast_days=4"

            val root = JSONObject(httpsGet(url))
            val current = root.getJSONObject("current")
            val daily = root.getJSONObject("daily")
            val hourly = root.optJSONObject("hourly")

            val temp = current.getDouble("temperature_2m")
            val feels = current.getDouble("apparent_temperature")
            val humid = current.getInt("relative_humidity_2m")
            val code = current.getInt("weather_code")
            val wind = current.getDouble("wind_speed_10m")

            val maxArr = daily.getJSONArray("temperature_2m_max")
            val minArr = daily.getJSONArray("temperature_2m_min")
            val codeArr = daily.optJSONArray("weather_code")
            val timeArr = daily.optJSONArray("time")
            val sunriseRaw = daily.optJSONArray("sunrise")?.optString(0, "").orEmpty()
            val sunsetRaw = daily.optJSONArray("sunset")?.optString(0, "").orEmpty()
            val sunriseLabel = sunriseRaw.substringAfter('T', "").take(5)
            val sunsetLabel = sunsetRaw.substringAfter('T', "").take(5)

            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val labelFmt = SimpleDateFormat("EEE", Locale.getDefault())
            val forecast = buildList {
                for (i in 0 until minOf(4, maxArr.length())) {
                    val rawDate = timeArr?.optString(i, "") ?: ""
                    val dayStr = if (i == 0) "Today" else runCatching {
                        parser.parse(rawDate)?.let { labelFmt.format(it) } ?: rawDate
                    }.getOrDefault(rawDate)
                    add(
                        DailyForecastItem(
                            dayLabel = dayStr,
                            weatherCode = codeArr?.optInt(i, code) ?: code,
                            highCelsius = maxArr.getDouble(i),
                            lowCelsius = minArr.getDouble(i)
                        )
                    )
                }
            }

            val hourlyForecast = buildList {
                if (hourly != null) {
                    val hTimes = hourly.optJSONArray("time")
                    val hTemps = hourly.optJSONArray("temperature_2m")
                    val hCodes = hourly.optJSONArray("weather_code")
                    if (hTimes != null && hTemps != null) {
                        val count = minOf(6, hTimes.length(), hTemps.length())
                        for (i in 0 until count) {
                            val rawTime = hTimes.optString(i, "")
                            val hhMm = rawTime.substringAfter('T', rawTime).take(5).ifBlank { "+${i}h" }
                            add(
                                com.m3widgetstudio.app.domain.model.HourlyForecastItem(
                                    hourLabel = hhMm,
                                    weatherCode = hCodes?.optInt(i, code) ?: code,
                                    tempCelsius = hTemps.optDouble(i, temp)
                                )
                            )
                        }
                    }
                }
            }

            val aqiUs: Int? = runCatching {
                val aqiJson = JSONObject(
                    httpsGet("https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$lat&longitude=$lon&current=us_aqi")
                )
                val curAqi = aqiJson.optJSONObject("current")
                if (curAqi != null && curAqi.has("us_aqi") && !curAqi.isNull("us_aqi")) {
                    curAqi.getInt("us_aqi").takeIf { it >= 0 }
                } else {
                    null
                }
            }.getOrNull()

            WeatherSnapshot.Ready(
                locationName = label,
                tempCelsius = temp,
                feelsLikeCelsius = feels,
                conditionLabel = wmoToLabel(code),
                weatherCode = code,
                humidityPercent = humid,
                windKmh = wind,
                dailyForecast = forecast,
                hourlyForecast = hourlyForecast,
                aqiUs = aqiUs,
                sunriseLabel = sunriseLabel,
                sunsetLabel = sunsetLabel,
                updatedAtMillis = System.currentTimeMillis()
            )
        } catch (_: UnknownHostException) {
            WeatherSnapshot.Error("Network unreachable. Check internet access.")
        } catch (_: SocketTimeoutException) {
            WeatherSnapshot.Error("Weather request timed out.")
        } catch (_: SSLException) {
            WeatherSnapshot.Error("Secure HTTPS connection failed.")
        } catch (_: Exception) {
            WeatherSnapshot.Error("Unable to fetch live weather right now.")
        }
    }

    @SuppressLint("MissingPermission")
    private fun lastKnownLocation(): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }
        var best: Location? = null
        providers.forEach { p ->
            runCatching {
                if (lm.isProviderEnabled(p)) {
                    val loc = lm.getLastKnownLocation(p)
                    if (loc != null && (best == null || loc.time > best!!.time)) best = loc
                }
            }
        }
        return best
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocode(lat: Double, lon: Double): String? {
        if (!Geocoder.isPresent()) return null
        return runCatching {
            val addr = Geocoder(context, Locale.getDefault()).getFromLocation(lat, lon, 1)?.firstOrNull()
            addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
        }.getOrNull()
    }

    private fun geocodeCity(city: String): Triple<Double, Double, String>? {
        val enc = URLEncoder.encode(city, "UTF-8")
        val json = JSONObject(httpsGet("https://geocoding-api.open-meteo.com/v1/search?name=$enc&count=1&language=en&format=json"))
        val arr = json.optJSONArray("results") ?: return null
        if (arr.length() == 0) return null
        val first = arr.getJSONObject(0)
        val name = first.getString("name")
        val cc = first.optString("country_code", "")
        return Triple(first.getDouble("latitude"), first.getDouble("longitude"), if (cc.isNotBlank()) "$name, $cc" else name)
    }

    private fun httpsGet(urlString: String): String {
        val parsed = URL(urlString)
        require(parsed.protocol.equals("https", ignoreCase = true)) { "HTTPS required" }
        val conn = (parsed.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", "M3WidgetStudio-Android/1.0")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("Weather HTTP error")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun sanitizeCity(raw: String): String {
        val clean = raw.replace(Regex("[\\u0000-\\u001F\\u007F]"), " ").replace(Regex("\\s+"), " ").trim().take(80)
        return if (clean.any { it.isLetterOrDigit() }) clean else ""
    }

    companion object {
        fun wmoToLabel(code: Int): String = when (code) {
            0 -> "Clear Sky"
            1 -> "Mostly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            51, 53, 55, 56, 57 -> "Drizzle"
            61, 63, 65, 66, 67 -> "Rain"
            71, 73, 75, 77 -> "Snow"
            80, 81, 82 -> "Showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Conditions"
        }
    }
}
