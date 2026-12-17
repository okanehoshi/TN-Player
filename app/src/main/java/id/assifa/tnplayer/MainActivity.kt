package id.assifa.tnplayer

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : Activity() {
    private var player: ExoPlayer? = null
    private lateinit var content: LinearLayout
    private lateinit var status: TextView
    private lateinit var playerView: PlayerView
    private val videos = mutableListOf<Uri>()
    private val history = mutableListOf<Uri>()
    private val purple = Color.rgb(153, 105, 220)
    private val deepPurple = Color.rgb(43, 27, 65)
    private val screenBackground = Color.rgb(17, 14, 24)
    private val cardBackground = Color.rgb(35, 28, 47)
    private val pickerRequest = 4102
    private var currentPage = "Beranda"
    private var currentVideo: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = screenBackground
        window.navigationBarColor = screenBackground
        buildShell()
        showPage("Beranda")
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(screenBackground)
            contentDescription = "TN Player, menu utama"
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 12, 16, 12)
            setBackgroundColor(deepPurple)
        }
        val brand = TextView(this).apply {
            text = "TN PLAYER"
            textSize = 23f
            setTextColor(Color.WHITE)
            letterSpacing = 0.08f
            contentDescription = "TN Player"
        }
        header.addView(brand, LinearLayout.LayoutParams(0, 56, 1f))
        header.addView(actionButton("Cari", "Cari video") { showSearchDialog() }, LinearLayout.LayoutParams(-2, 48))
        header.addView(actionButton("⚙", "Pengaturan") { showPage("Pengaturan") }, LinearLayout.LayoutParams(52, 48))
        root.addView(header)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 18)
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(4, 7, 4, 7)
            setBackgroundColor(deepPurple)
        }
        listOf("Beranda", "Folder", "Playlist", "Riwayat", "Privat").forEach { page ->
            val b = Button(this).apply {
                text = page
                textSize = 11f
                isAllCaps = false
                contentDescription = "Buka menu $page"
                setOnClickListener { showPage(page) }
                setTextColor(Color.WHITE)
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(if (page == currentPage) purple else deepPurple))
                minWidth = 0
                setPadding(2, 4, 2, 4)
            }
            nav.addView(b, LinearLayout.LayoutParams(0, 54, 1f))
        }
        root.addView(nav)
        setContentView(root)
    }

    private fun showPage(page: String) {
        currentPage = page
        content.removeAllViews()
        when (page) {
            "Beranda" -> showHome()
            "Folder" -> showFolders()
            "Playlist" -> showPlaylist()
            "Riwayat" -> showHistory()
            "Privat" -> showPrivate()
            "Pengaturan" -> showSettings()
            "Pemutar" -> showPlayerPage()
            else -> showHome()
        }
    }

    private fun showHome() {
        addHeading("Beranda")
        addText("Pemutar video lokal • MP4 dan MKV", 14, Color.LTGRAY)
        addActionCard("Pilih video", "Telusuri penyimpanan perangkat dan buka video.") { openVideoPicker() }
        addSection("JELAJAHI")
        addActionCard("Semua video", "Lihat video yang sudah dipilih di TN Player.") { showPage("Folder") }
        addActionCard("Folder", "Jelajahi video berdasarkan folder perangkat.") { showPage("Folder") }
        addActionCard("Playlist", "Kumpulan video pilihan.") { showPage("Playlist") }
        addActionCard("Riwayat pemutaran", "Buka video yang terakhir diputar.") { showPage("Riwayat") }
        addActionCard("Folder privat", "Area privat dengan akses terkunci.") { showPage("Privat") }
        addSection("FITUR PEMUTAR")
        addActionCard("Subtitle", "Atur trek, ukuran, warna, dan pembacaan subtitle digital.") { showSubtitleOptions() }
        addActionCard("Equalizer", "Pengaturan suara untuk pemutaran video.") { showEqualizerDialog() }
        addActionCard("Kecepatan pemutaran", "Atur kecepatan video.") { showSpeedDialog() }
        addActionCard("OCR subtitle hardsub", "Konversi tulisan subtitle yang tertanam di gambar menjadi teks digital offline yang dapat dibaca TalkBack.") {
            infoDialog("OCR subtitle hardsub", "Fitur OCR dan sinkronisasi subtitle masih dalam tahap pengembangan. Subtitle asli pada video tetap dipertahankan.")
        }
        addText("Streaming dan unduhan subtitle online tidak disertakan.", 12, Color.LTGRAY)
        if (currentVideo != null) addActionCard("Lanjutkan video terakhir", "Kembali ke pemutaran video.") { showPage("Pemutar") }
    }

    private fun showFolders() {
        addHeading("File Explorer")
        addText("Pustaka video lokal", 14, Color.LTGRAY)
        addActionCard("Pilih video dari perangkat", "Buka pemilih berkas Android.") { openVideoPicker() }
        addSection("VIDEO")
        if (videos.isEmpty()) addText("Belum ada video. Pilih video dari perangkat untuk mulai mengisi pustaka.", 16, Color.WHITE)
        videos.toList().forEachIndexed { index, uri ->
            addActionCard("Video ${index + 1}", uri.lastPathSegment ?: "Video lokal") { startPlayback(uri) }
        }
    }

    private fun showPlaylist() {
        addHeading("Playlist")
        addActionCard("Tambah video ke playlist", "Pilih video dari penyimpanan perangkat.") { openVideoPicker() }
        addText("Playlist akan menampilkan kumpulan video yang kamu tambahkan.", 15, Color.LTGRAY)
        videos.forEachIndexed { index, uri ->
            addActionCard("Video ${index + 1}", uri.lastPathSegment ?: "Video") { startPlayback(uri) }
        }
    }

    private fun showHistory() {
        addHeading("Riwayat pemutaran")
        if (history.isEmpty()) {
            addText("Belum ada riwayat. Video yang diputar akan muncul di sini.", 16, Color.WHITE)
        } else {
            history.asReversed().distinct().forEachIndexed { index, uri ->
                addActionCard("Terakhir diputar ${index + 1}", uri.lastPathSegment ?: "Video") { startPlayback(uri) }
            }
            addActionCard("Hapus riwayat", "Kosongkan daftar riwayat pemutaran.") {
                history.clear()
                showPage("Riwayat")
            }
        }
    }

    private fun showPrivate() {
        addHeading("Folder privat")
        addText("Simpan video pribadi di area yang dilindungi.", 15, Color.LTGRAY)
        addActionCard("Buka kunci folder privat", "Fitur penguncian dan pemindahan berkas privat belum diaktifkan pada versi ini.") {
            infoDialog("Folder privat", "Antarmuka folder privat sudah disiapkan. Penyimpanan aman dan autentikasi belum diimplementasikan.")
        }
    }

    private fun showSettings() {
        addHeading("Pengaturan")
        addSection("PEMUTAR")
        addActionCard("Pemutaran", "Kontrol otomatis, orientasi layar, dan perilaku pemutar.") { infoDialog("Pemutaran", "Pengaturan lanjutan pemutar akan diaktifkan bertahap.") }
        addActionCard("Decoder", "Pengaturan kompatibilitas pemutaran.") { infoDialog("Decoder", "Saat ini TN Player menggunakan Media3/ExoPlayer dan decoder yang tersedia di perangkat.") }
        addActionCard("Layar dan tema", "Tampilan gelap ungu TN Player.") { infoDialog("Tema", "Tema gelap ungu aktif.") }
        addSection("AUDIO DAN SUBTITLE")
        addActionCard("Equalizer", "Pengaturan efek suara.") { showEqualizerDialog() }
        addActionCard("Subtitle", "Ukuran, warna, bahasa, dan pembacaan TalkBack.") { showSubtitleOptions() }
        addActionCard("OCR subtitle hardsub", "Konversi subtitle tertanam ke teks digital secara offline.") {
            infoDialog("OCR subtitle hardsub", "Mesin OCR lokal dan sinkronisasi otomatis belum tersedia pada build ini.")
        }
        addSection("FITUR TAMBAHAN")
        addActionCard("Picture-in-Picture", "Mode video mengambang.") { infoDialog("Picture-in-Picture", "Mode PiP belum diaktifkan pada versi ini.") }
        addActionCard("Kontrol gestur", "Kecerahan, volume, dan pencarian waktu melalui gestur.") { infoDialog("Kontrol gestur", "Kontrol gestur lanjutan belum diimplementasikan.") }
        addActionCard("Tentang TN Player", "Pemutar video lokal yang mengutamakan aksesibilitas.") { infoDialog("TN Player", "TN Player dibuat dengan navigasi ramah TalkBack dan pengembangan subtitle digital offline.") }
    }

    private fun showPlayerPage() {
        addHeading("Sedang diputar")
        playerView = PlayerView(this).apply {
            useController = true
            setBackgroundColor(Color.BLACK)
            contentDescription = "Kontrol pemutar video. Geser fokus TalkBack untuk menjelajahi tombol putar, jeda, dan posisi video."
            player = this@MainActivity.player
        }
        content.addView(playerView, LinearLayout.LayoutParams(-1, 230))
        status = TextView(this).apply {
            text = "Video siap diputar."
            textSize = 16f
            setTextColor(Color.WHITE)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            contentDescription = text.toString()
            setPadding(4, 12, 4, 12)
        }
        content.addView(status)
        addActionCard("Subtitle", "Pilih dan atur subtitle.") { showSubtitleOptions() }
        addActionCard("Equalizer", "Atur suara.") { showEqualizerDialog() }
        addActionCard("Kecepatan", "Atur kecepatan pemutaran.") { showSpeedDialog() }
        addActionCard("Picture-in-Picture", "Mode video mengambang.") { infoDialog("PiP", "Picture-in-Picture belum diaktifkan.") }
    }

    private fun addHeading(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 25f
            setTextColor(Color.WHITE)
            setPadding(2, 4, 2, 8)
            contentDescription = value
        })
    }

    private fun addSection(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 12f
            letterSpacing = 0.12f
            setTextColor(purple)
            setPadding(4, 18, 4, 8)
        })
    }

    private fun addText(value: String, size: Int, color: Int) {
        content.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            setPadding(4, 5, 4, 10)
        })
    }

    private fun addActionCard(title: String, description: String, action: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 12)
            setBackgroundColor(cardBackground)
            isFocusable = true
            isClickable = true
            contentDescription = "$title. $description"
            setOnClickListener { action() }
        }
        card.addView(TextView(this).apply {
            text = title
            textSize = 17f
            setTextColor(Color.WHITE)
            isImportantForAccessibility = false
        })
        card.addView(TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 3, 0, 0)
            isImportantForAccessibility = false
        })
        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 9 })
    }

    private fun actionButton(label: String, description: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            contentDescription = description
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple))
            setOnClickListener { action() }
        }
    }

    private fun showSearchDialog() {
        val input = android.widget.EditText(this).apply { hint = "Nama video" }
        AlertDialog.Builder(this).setTitle("Cari video").setView(input)
            .setPositiveButton("Cari") { _, _ ->
                val query = input.text.toString().trim()
                val found = videos.firstOrNull { (it.lastPathSegment ?: "").contains(query, true) }
                if (found != null) startPlayback(found)
                else infoDialog("Hasil pencarian", "Video dengan nama tersebut belum ditemukan di daftar yang dipilih.")
            }.setNegativeButton("Batal", null).show()
    }

    private fun showSubtitleOptions() {
        AlertDialog.Builder(this).setTitle("Subtitle")
            .setItems(arrayOf("Pilih subtitle dari perangkat", "Ukuran teks", "Warna subtitle", "Pembacaan subtitle digital TalkBack", "Konversi OCR hardsub (offline)")) { _, which ->
                when (which) {
                    0 -> openSubtitlePicker()
                    1 -> infoDialog("Ukuran teks", "Pengaturan ukuran subtitle akan tersedia pada pengembangan berikutnya.")
                    2 -> infoDialog("Warna subtitle", "Pengaturan warna subtitle akan tersedia pada pengembangan berikutnya.")
                    3 -> infoDialog("Subtitle digital TalkBack", "Pembacaan teks subtitle yang tersinkron memerlukan modul OCR dan sinkronisasi yang masih dikembangkan.")
                    4 -> infoDialog("OCR hardsub", "Konversi subtitle yang tertanam di gambar menjadi teks digital offline belum aktif pada build ini.")
                }
            }.setNegativeButton("Tutup", null).show()
    }

    private fun showEqualizerDialog() {
        AlertDialog.Builder(this).setTitle("Equalizer")
            .setMessage("Panel equalizer akan disediakan untuk pengaturan karakter suara.")
            .setPositiveButton("Mengerti", null).show()
    }

    private fun showSpeedDialog() {
        val speeds = arrayOf("0,5×", "0,75×", "1,0× (Normal)", "1,25×", "1,5×", "2,0×")
        AlertDialog.Builder(this).setTitle("Kecepatan pemutaran").setItems(speeds) { _, which ->
            val values = floatArrayOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)
            player?.setPlaybackSpeed(values[which])
            if (currentPage != "Pemutar") showPage("Pemutar")
        }.setNegativeButton("Batal", null).show()
    }

    private fun openVideoPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
        }
        startActivityForResult(intent, pickerRequest)
    }

    private fun openSubtitlePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/*"
        }
        startActivityForResult(intent, pickerRequest + 1)
    }

    @Deprecated("Deprecated by Android, retained for minSdk 23 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { }
        when (requestCode) {
            pickerRequest -> {
                if (!videos.contains(uri)) videos.add(uri)
                startPlayback(uri)
            }
            pickerRequest + 1 -> infoDialog("Subtitle dipilih", "Berkas subtitle dipilih. Integrasi pembacaan trek subtitle eksternal akan dilengkapi pada tahap berikutnya.")
        }
    }

    private fun startPlayback(uri: Uri) {
        currentVideo = uri
        if (!history.contains(uri)) history.add(uri)
        player?.release()
        player = ExoPlayer.Builder(this).build().also { exo ->
            exo.setMediaItem(MediaItem.fromUri(uri))
            exo.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (::status.isInitialized) {
                        status.text = when (playbackState) {
                            Player.STATE_BUFFERING -> "Video sedang dimuat."
                            Player.STATE_READY -> "Video siap diputar."
                            Player.STATE_ENDED -> "Pemutaran video selesai."
                            Player.STATE_IDLE -> "Pemutar siap."
                            else -> "Status pemutaran berubah."
                        }
                        status.announceForAccessibility(status.text)
                    }
                }
            })
            exo.prepare()
            exo.playWhenReady = true
        }
        showPage("Pemutar")
        playerView.player = player
    }

    private fun infoDialog(title: String, message: String) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("Tutup", null).show()
    }

    override fun onBackPressed() {
        if (currentPage != "Beranda") showPage("Beranda") else super.onBackPressed()
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}