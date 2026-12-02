package com.example

import com.example.data.local.DefaultLauncherData
import com.example.data.model.AppCategory
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.DigitalClockConfig
import com.example.data.model.HomeFilter
import com.example.data.model.LocationConfig
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerTimes
import com.example.util.CategoryFocusContext
import com.example.util.CategoryFocusState
import com.example.util.FocusMemoryEntry
import com.example.util.HijriDateUtil
import com.example.util.LauncherSearchUtil
import com.example.util.PrayerCalculatorUtil
import com.example.util.PrayerScheduleUtil
import com.example.util.StreamKind
import com.example.util.UrlValidator
import com.example.util.VoiceShortcutType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class LauncherUtilsTest {

    @Test
    fun `url validator accepts http and https and rejects unsafe schemes`() {
        assertTrue(UrlValidator.isValidHttpUrl("https://ott-balancer.tvri.go.id/live/eds/Nasional/hls/Nasional.m3u8"))
        assertTrue(UrlValidator.isValidHttpUrl("http://192.168.1.10:8080/live.m3u8"))
        assertFalse(UrlValidator.isValidHttpUrl("javascript:alert(1)"))
        assertFalse(UrlValidator.isValidHttpUrl("not-a-url"))
        assertFalse(UrlValidator.isValidHttpUrl(""))
    }

    @Test
    fun `stream classifier detects HLS YouTube and Web portals`() {
        assertEquals(
            StreamKind.HLS_OR_MEDIA,
            UrlValidator.classifyStream("https://example.com/stream/playlist.m3u8")
        )
        assertEquals(
            StreamKind.YOUTUBE_EMBED,
            UrlValidator.classifyStream("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        )
        assertEquals(
            StreamKind.WEB_PORTAL,
            UrlValidator.classifyStream("https://www.rctiplus.com/tv/rcti")
        )
    }

    @Test
    fun `youtube embed normalizer converts watch and short links`() {
        assertEquals(
            "https://www.youtube.com/embed/abc123?autoplay=1",
            UrlValidator.normalizeYouTubeEmbedUrl("https://www.youtube.com/watch?v=abc123")
        )
        assertEquals(
            "https://www.youtube.com/embed/xyz789?autoplay=1",
            UrlValidator.normalizeYouTubeEmbedUrl("https://youtu.be/xyz789")
        )
        assertEquals(
            "https://www.youtube.com/channel/UC4R8DWoMoI7CAwX8_LjQHig/live",
            UrlValidator.normalizeExternalPlayUrl("https://www.youtube.com/embed/live_stream?channel=UC4R8DWoMoI7CAwX8_LjQHig&autoplay=1")
        )
        assertEquals(
            "https://www.youtube.com/watch?v=abc123",
            UrlValidator.normalizeExternalPlayUrl("https://www.youtube.com/embed/abc123?autoplay=1")
        )
    }

    @Test
    fun `prayer schedule validator and next prayer calculation`() {
        assertTrue(PrayerScheduleUtil.isValidTimeHHMM("04:12"))
        assertTrue(PrayerScheduleUtil.isValidTimeHHMM("23:59"))
        assertFalse(PrayerScheduleUtil.isValidTimeHHMM("24:00"))
        assertFalse(PrayerScheduleUtil.isValidTimeHHMM("4:12"))

        val prayers = PrayerTimes(
            subuh = "04:12",
            dzuhur = "11:48",
            ashar = "15:12",
            maghrib = "17:58",
            isya = "19:12"
        )

        val afternoon = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 14)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        val nextAfternoon = PrayerScheduleUtil.findNextPrayer(prayers, afternoon)
        assertEquals("Ashar", nextAfternoon.name)
        assertEquals("1j 12m lagi", nextAfternoon.remainingLabel)
        assertEquals("01:12:00", nextAfternoon.remainingHhMmSs)

        val lateNight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 22)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        val nextLateNight = PrayerScheduleUtil.findNextPrayer(prayers, lateNight)
        assertEquals("Subuh", nextLateNight.name)
    }

    @Test
    fun `astronomical prayer calculator produces valid ordered HHMM times and applies method and ihtiyat`() {
        val jakartaTimeZone = TimeZone.getTimeZone("Asia/Jakarta")
        val cal = Calendar.getInstance(jakartaTimeZone).apply {
            set(2026, Calendar.DECEMBER, 1, 12, 0, 0)
        }
        val baseTimes = PrayerCalculatorUtil.calculate(
            latitude = -6.2088,
            longitude = 106.8456,
            calendar = cal,
            timeZone = jakartaTimeZone,
            method = PrayerCalculationMethod.KEMENAG_RI,
            ihtiyatMinutes = 0
        )
        val plusTwoTimes = PrayerCalculatorUtil.calculate(
            latitude = -6.2088,
            longitude = 106.8456,
            calendar = cal,
            timeZone = jakartaTimeZone,
            method = PrayerCalculationMethod.KEMENAG_RI,
            ihtiyatMinutes = 2
        )
        assertEquals(
            PrayerScheduleUtil.shiftTimeMinutes(baseTimes.dzuhur, 2),
            plusTwoTimes.dzuhur
        )

        val makkahTz = TimeZone.getTimeZone("Asia/Riyadh")
        val makkahCal = Calendar.getInstance(makkahTz).apply {
            set(2026, Calendar.DECEMBER, 1, 12, 0, 0)
        }
        val makkahTimes = PrayerCalculatorUtil.calculate(
            latitude = 21.4225,
            longitude = 39.8262,
            calendar = makkahCal,
            timeZone = makkahTz,
            method = PrayerCalculationMethod.UMM_AL_QURA,
            ihtiyatMinutes = 0
        )
        val maghribMin = PrayerScheduleUtil.toMinutesOfDay(makkahTimes.maghrib)!!
        val isyaMin = PrayerScheduleUtil.toMinutesOfDay(makkahTimes.isya)!!
        assertEquals(90, (isyaMin - maghribMin + 1440) % 1440)
    }

    @Test
    fun `digital clock resolves location timezone and formats 12h and 24h parts`() {
        val makassarLoc = LocationConfig(
            cityName = "Makassar",
            timeZoneId = "Asia/Makassar"
        )
        val followConfig = DigitalClockConfig(
            use24Hour = false,
            showSeconds = true,
            timeZoneMode = ClockTimeZoneMode.FOLLOW_LOCATION
        )
        val resolvedTz = HijriDateUtil.resolveTimeZone(followConfig, makassarLoc)
        assertEquals("Asia/Makassar", resolvedTz.id)
        assertEquals("WITA", HijriDateUtil.shortTimeZoneLabel(resolvedTz))

        val cal = Calendar.getInstance(resolvedTz).apply {
            set(2026, Calendar.DECEMBER, 1, 15, 7, 9)
        }
        val parts12 = HijriDateUtil.formatClockParts(cal, followConfig, resolvedTz)
        assertEquals("03", parts12.hours)
        assertEquals("07", parts12.minutes)
        assertEquals("09", parts12.seconds)
        assertEquals("PM", parts12.amPm)
        assertEquals("WITA", parts12.timeZoneBadge)
        assertEquals("03:07:09 PM", parts12.formattedFull)

        val parts24 = HijriDateUtil.formatClockParts(
            cal,
            followConfig.copy(use24Hour = true, showSeconds = false),
            resolvedTz
        )
        assertEquals("15:07", parts24.formattedFull)
        assertEquals(null, parts24.amPm)
    }

    @Test
    fun `voice search strips command prefixes and matches apps channels matches and shortcuts`() {
        assertEquals("YouTube", LauncherSearchUtil.extractSearchKeywords("Buka aplikasi YouTube"))
        assertEquals("TVRI Nasional", LauncherSearchUtil.extractSearchKeywords("Putar channel TVRI Nasional"))
        assertEquals("Masjidil Haram", LauncherSearchUtil.extractSearchKeywords("Tonton siaran Masjidil Haram"))

        val youtubeResult = LauncherSearchUtil.search(
            query = "buka youtube",
            apps = DefaultLauncherData.curatedStreamingApps,
            channels = DefaultLauncherData.defaultChannels,
            matches = DefaultLauncherData.defaultMatches,
            playStoreCatalog = DefaultLauncherData.playStoreCatalog
        )
        assertTrue(youtubeResult.apps.any { it.name.contains("YouTube", ignoreCase = true) })
        assertTrue(youtubeResult.playStoreItems.any { it.name.contains("YouTube", ignoreCase = true) })

        val channelResult = LauncherSearchUtil.search(
            query = "nonton tvri",
            apps = DefaultLauncherData.curatedStreamingApps,
            channels = DefaultLauncherData.defaultChannels,
            matches = DefaultLauncherData.defaultMatches,
            playStoreCatalog = DefaultLauncherData.playStoreCatalog
        )
        assertTrue(channelResult.channels.any { it.name.contains("TVRI", ignoreCase = true) })

        val shortcutResult = LauncherSearchUtil.search(
            query = "buka play store",
            apps = DefaultLauncherData.curatedStreamingApps,
            channels = DefaultLauncherData.defaultChannels,
            matches = DefaultLauncherData.defaultMatches,
            playStoreCatalog = DefaultLauncherData.playStoreCatalog
        )
        assertTrue(shortcutResult.shortcutActions.contains(VoiceShortcutType.OPEN_PLAY_STORE))
    }

    @Test
    fun `curated apps span all categories and search matches category labels`() {
        val apps = DefaultLauncherData.curatedStreamingApps
        assertTrue(apps.any { it.category == AppCategory.ENTERTAINMENT })
        assertTrue(apps.any { it.category == AppCategory.TOOLS })
        assertTrue(apps.any { it.category == AppCategory.GAMES })
        assertTrue(apps.any { it.category == AppCategory.SYSTEM })

        val gamesSearch = LauncherSearchUtil.search(
            query = "games",
            apps = apps,
            channels = emptyList(),
            matches = emptyList(),
            playStoreCatalog = emptyList()
        )
        assertTrue(gamesSearch.apps.any { it.category == AppCategory.GAMES })
    }

    @Test
    fun `category focus state persists last focused item per horizontal category and restores safely`() {
        val entCtx = CategoryFocusContext.forAppCategory(AppCategory.ENTERTAINMENT, HomeFilter.ALL)
        val toolsCtx = CategoryFocusContext.forAppCategory(AppCategory.TOOLS, HomeFilter.ALL)
        val allCtx = CategoryFocusContext.forAppCategory(AppCategory.ALL, HomeFilter.ALL)

        var state = CategoryFocusState()
            .record(
                contextKey = entCtx,
                entry = FocusMemoryEntry(itemKey = "cat_app_vidio", scrollIndex = 2, label = "Vidio")
            )
            .record(
                contextKey = toolsCtx,
                entry = FocusMemoryEntry(itemKey = "cat_app_vlc", scrollIndex = 1, label = "VLC")
            )
            .record(
                contextKey = allCtx,
                entry = FocusMemoryEntry(
                    itemKey = "channel_2",
                    scrollIndex = 1,
                    parentScrollIndex = 6,
                    label = "TVRI Nasional"
                ),
                additionalContextKey = CategoryFocusContext.SHELF_CHANNELS
            )

        assertEquals("cat_app_vidio", state.entryFor(entCtx)?.itemKey)
        assertEquals("cat_app_vlc", state.entryFor(toolsCtx)?.itemKey)
        assertEquals("channel_2", state.entryFor(allCtx)?.itemKey)
        assertEquals("channel_2", state.entryFor(CategoryFocusContext.SHELF_CHANNELS)?.itemKey)

        // Switching back to Entertainment resolves exact saved item even if list order shifted.
        val resolvedEnt = state.resolveTarget(
            entCtx,
            listOf("cat_app_youtube", "cat_app_netflix", "cat_app_spotify", "cat_app_vidio")
        )
        assertEquals("cat_app_vidio", resolvedEnt?.itemKey)
        assertEquals(3, resolvedEnt?.scrollIndex)

        // If previously focused item was removed, falls back gracefully to clamped scroll index.
        val fallbackChannel = state.resolveTarget(
            CategoryFocusContext.SHELF_CHANNELS,
            listOf("channel_1", "channel_3")
        )
        assertEquals("channel_3", fallbackChannel?.itemKey)
        assertEquals(1, fallbackChannel?.scrollIndex)

        // Empty list returns null without throwing.
        assertEquals(null, state.resolveTarget(toolsCtx, emptyList()))

        // Clearing one context leaves others intact.
        state = state.clearContext(toolsCtx)
        assertEquals(null, state.entryFor(toolsCtx))
        assertEquals("cat_app_vidio", state.entryFor(entCtx)?.itemKey)
    }
}
