package com.example.yasakkelime   // <-- BU SATIRI SILME: kendi projendeki ilk satir neyse o kalsin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.delay

// ---------------------------------------------------------------
// 1) VERI MODELLERI
// ---------------------------------------------------------------

/** Bir oyun karti: anlatilacak kelime + soylenmesi yasak 5 kelime */
data class Kart(val kelime: String, val yasaklar: List<String>)

/** Biten bir oyunun skor kaydi */
data class SkorKaydi(val takim1: String, val puan1: Int, val takim2: String, val puan2: Int)

/** Uygulamadaki ekranlar */
enum class Ekran { ANA, NASIL_OYNANIR, AYARLAR, HAZIR, OYUN, TUR_SONU, OYUN_SONU, SKORLAR }

/** Uygulamanin icine gomulu kelime kartlari (internet olmasa da oyun calisir) */
val kelimeler = listOf(
    Kart("Futbol", listOf("Top", "Gol", "Kale", "Maç", "Saha")),
    Kart("Öğretmen", listOf("Okul", "Ders", "Öğrenci", "Sınıf", "Tahta")),
    Kart("Telefon", listOf("Aramak", "Mesaj", "Akıllı", "Şarj", "Ekran")),
    Kart("İstanbul", listOf("Boğaz", "Şehir", "Köprü", "Galata", "Kalabalık")),
    Kart("Kahve", listOf("Türk", "Fincan", "İçmek", "Kafein", "Fal")),
    Kart("Uçak", listOf("Pilot", "Uçmak", "Havalimanı", "Kanat", "Bilet")),
    Kart("Doktor", listOf("Hastane", "Hasta", "İlaç", "Muayene", "Sağlık")),
    Kart("Kitap", listOf("Okumak", "Sayfa", "Yazar", "Roman", "Kütüphane")),
    Kart("Deniz", listOf("Su", "Yüzmek", "Dalga", "Tuzlu", "Plaj")),
    Kart("Bilgisayar", listOf("Klavye", "Ekran", "Fare", "İnternet", "Laptop")),
    Kart("Pizza", listOf("İtalyan", "Hamur", "Peynir", "Dilim", "Sucuk")),
    Kart("Kış", listOf("Kar", "Soğuk", "Mevsim", "Mont", "Yaz")),
    Kart("Sinema", listOf("Film", "Perde", "Bilet", "Patlamış mısır", "Salon")),
    Kart("Araba", listOf("Direksiyon", "Tekerlek", "Sürmek", "Benzin", "Trafik")),
    Kart("Kedi", listOf("Miyav", "Hayvan", "Tüy", "Köpek", "Pati")),
    Kart("Üniversite", listOf("Öğrenci", "Kampüs", "Bölüm", "Hoca", "Diploma")),
    Kart("Yazılım", listOf("Kod", "Program", "Bilgisayar", "Geliştirici", "Uygulama")),
    Kart("Düğün", listOf("Gelin", "Damat", "Evlilik", "Takı", "Halay")),
    Kart("Çay", listOf("Bardak", "Demlik", "İçmek", "Rize", "Şeker")),
    Kart("Basketbol", listOf("Pota", "Top", "Smaç", "NBA", "Sayı")),
    Kart("Güneş", listOf("Sıcak", "Işık", "Gündüz", "Yıldız", "Ay")),
    Kart("Market", listOf("Alışveriş", "Kasa", "Sepet", "Ürün", "Para")),
    Kart("Gitar", listOf("Tel", "Müzik", "Çalmak", "Enstrüman", "Akor")),
    Kart("Sınav", listOf("Soru", "Not", "Çalışmak", "Final", "Vize")),
    Kart("Tatil", listOf("Yaz", "Otel", "Deniz", "Gezmek", "İzin")),
    Kart("Otobüs", listOf("Durak", "Şoför", "Yolcu", "Bilet", "Toplu taşıma")),
    Kart("Dondurma", listOf("Soğuk", "Külah", "Yaz", "Maraş", "Tatlı")),
    Kart("Polis", listOf("Suç", "Karakol", "Hırsız", "Üniforma", "Ceza")),
    Kart("Yağmur", listOf("Şemsiye", "Bulut", "Islanmak", "Su", "Damla")),
    Kart("Fotoğraf", listOf("Kamera", "Çekmek", "Resim", "Poz", "Selfie")),
    Kart("Berber", listOf("Saç", "Tıraş", "Makas", "Sakal", "Kesmek")),
    Kart("Uyku", listOf("Yatak", "Rüya", "Gece", "Yorgun", "Yastık")),
    Kart("Köprü", listOf("Boğaz", "Geçmek", "Nehir", "Asma", "Yol")),
    Kart("Ekmek", listOf("Fırın", "Un", "Somun", "Kahvaltı", "Hamur")),
    Kart("Android", listOf("Telefon", "Google", "Uygulama", "iOS", "Robot")),
    Kart("Satranç", listOf("Şah", "Mat", "Piyon", "Tahta", "Vezir")),
    Kart("Bayram", listOf("Tatil", "Şeker", "Ramazan", "Kurban", "Harçlık")),
    Kart("Ayna", listOf("Bakmak", "Yansıma", "Cam", "Kendin", "Görmek")),
    Kart("Kamp", listOf("Çadır", "Ateş", "Orman", "Doğa", "Uyku tulumu")),
    Kart("Müze", listOf("Tarih", "Eser", "Sergi", "Gezmek", "Eski"))
)

// ---------------------------------------------------------------
// 2) OYUN MANTIGI (ViewModel)
//    Butun oyun durumu burada tutulur. Ekran donse bile kaybolmaz.
// ---------------------------------------------------------------

class OyunViewModel : ViewModel() {

    // Hangi ekrandayiz?
    var ekran by mutableStateOf(Ekran.ANA)

    // Ayarlar
    var takim1 by mutableStateOf("Takım 1")
    var takim2 by mutableStateOf("Takım 2")
    var turSuresi by mutableStateOf(60)   // saniye
    var pasHakki by mutableStateOf(3)
    var turSayisi by mutableStateOf(3)    // her takim kac tur oynayacak

    // Oyun durumu
    var puan1 by mutableStateOf(0)
    var puan2 by mutableStateOf(0)
    var aktifTakim by mutableStateOf(1)   // 1 veya 2
    var oynananTur by mutableStateOf(0)   // toplam oynanan tur sayisi

    // Tur durumu
    var kalanSure by mutableStateOf(0)
    var kalanPas by mutableStateOf(0)
    var turPuani by mutableStateOf(0)
    var deste by mutableStateOf(kelimeler)
    var kartIndex by mutableStateOf(0)

    // Skor gecmisi
    val skorlar = mutableStateListOf<SkorKaydi>()

    val aktifTakimAdi: String get() = if (aktifTakim == 1) takim1 else takim2
    val aktifKart: Kart get() = deste[kartIndex]

    /** Yeni oyun: puanlari sifirla, kartlari karistir */
    fun oyunuBaslat() {
        if (takim1.isBlank()) takim1 = "Takım 1"
        if (takim2.isBlank()) takim2 = "Takım 2"
        puan1 = 0
        puan2 = 0
        aktifTakim = 1
        oynananTur = 0
        deste = aktifKelimeler.shuffled()
        kartIndex = 0
        ekran = Ekran.HAZIR
    }

    /** Sirasi gelen takim "Basla"ya basinca */
    fun turuBaslat() {
        kalanSure = turSuresi
        kalanPas = pasHakki
        turPuani = 0
        ekran = Ekran.OYUN
    }

    private fun sonrakiKart() {
        if (kartIndex + 1 >= deste.size) {
            deste = aktifKelimeler.shuffled()   // kartlar bittiyse yeniden karistir
            kartIndex = 0
        } else {
            kartIndex++
        }
    }

    fun dogru() { turPuani++; sonrakiKart() }

    fun tabu() { turPuani--; sonrakiKart() }

    fun pas() {
        if (kalanPas > 0) { kalanPas--; sonrakiKart() }
    }

    /** Sure bitince cagrilir */
    fun turuBitir() {
        if (aktifTakim == 1) puan1 += turPuani else puan2 += turPuani
        oynananTur++
        sonrakiKart()   // yarim kalan karti sonraki takim gormesin
        ekran = Ekran.TUR_SONU
    }

    /** Tur sonu ekraninda "Devam"a basinca */
    fun devamEt() {
        if (oynananTur >= turSayisi * 2) {
            val kayit = SkorKaydi(takim1, puan1, takim2, puan2)
            skorlar.add(0, kayit)
            skoruKaydet(kayit)      // Firestore'a yaz
            ekran = Ekran.OYUN_SONU
        } else {
            aktifTakim = if (aktifTakim == 1) 2 else 1
            ekran = Ekran.HAZIR
        }
    }

    // ---------------- FIREBASE (Firestore) ----------------

    private val db = FirebaseFirestore.getInstance()

    /** Oyunda kullanilacak kartlar. Firestore'dan gelirse onlar, gelmezse gomulu liste. */
    private var aktifKelimeler: List<Kart> = kelimeler

    init {
        // Uygulama acilinca veritabanindan skorlari ve kelimeleri cek
        skorlariYukle()
        kelimeleriYukle()
    }

    /** "skorlar" koleksiyonundan son 50 oyunu, en yeni en ustte olacak sekilde okur */
    private fun skorlariYukle() {
        db.collection("skorlar")
            .orderBy("tarih", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .addOnSuccessListener { sonuc ->
                skorlar.clear()
                for (belge in sonuc) {
                    skorlar.add(
                        SkorKaydi(
                            belge.getString("takim1") ?: "",
                            (belge.getLong("puan1") ?: 0L).toInt(),
                            belge.getString("takim2") ?: "",
                            (belge.getLong("puan2") ?: 0L).toInt()
                        )
                    )
                }
            }
    }

    /** Biten oyunun skorunu "skorlar" koleksiyonuna yeni belge olarak ekler */
    private fun skoruKaydet(kayit: SkorKaydi) {
        val veri = hashMapOf(
            "takim1" to kayit.takim1,
            "puan1" to kayit.puan1,
            "takim2" to kayit.takim2,
            "puan2" to kayit.puan2,
            "tarih" to System.currentTimeMillis()
        )
        db.collection("skorlar").add(veri)
    }

    /** "kelimeler" koleksiyonunu okur. Bossa gomulu kartlari veritabanina yukler. */
    private fun kelimeleriYukle() {
        db.collection("kelimeler").get()
            .addOnSuccessListener { sonuc ->
                val liste = sonuc.mapNotNull { belge ->
                    val kelime = belge.getString("kelime")
                    val yasaklar = belge.get("yasaklar") as? List<*>
                    if (kelime != null && yasaklar != null) Kart(kelime, yasaklar.map { it.toString() }) else null
                }
                if (liste.isEmpty()) {
                    kelimeleriVeritabaninaYukle()
                } else {
                    aktifKelimeler = liste
                }
            }
        // Internet yoksa hicbir sey olmaz, oyun gomulu kartlarla calisir
    }

    /** Ilk calistirmada bir kere: gomulu 40 karti Firestore'a yazar */
    private fun kelimeleriVeritabaninaYukle() {
        for (kart in kelimeler) {
            val veri = hashMapOf("kelime" to kart.kelime, "yasaklar" to kart.yasaklar)
            db.collection("kelimeler").document(kart.kelime).set(veri)
        }
    }

    val kazananMetni: String
        get() = when {
            puan1 > puan2 -> "Kazanan: $takim1"
            puan2 > puan1 -> "Kazanan: $takim2"
            else -> "Berabere!"
        }
}

// ---------------------------------------------------------------
// 3) ACTIVITY: uygulamanin giris noktasi
// ---------------------------------------------------------------

class MainActivity : ComponentActivity() {

    private val vm: OyunViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // Arka plan: yukarida gokyuzu mavisi, asagida cimen yesili
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Gok, GokAcik, Cimen)))
                        .systemBarsPadding()
                ) {
                    Uygulama(vm)
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// 4) TASARIM: renkler ve tekrar kullanilan parcalar
// ---------------------------------------------------------------

val Gok = Color(0xFF6EC6F0)
val GokAcik = Color(0xFFBFE8F7)
val Cimen = Color(0xFF9BD85A)
val Krem = Color(0xFFFFF4D6)
val Kahve = Color(0xFF9A6332)
val KoyuKahve = Color(0xFF5E3A1A)
val Yesil = Color(0xFF58B947)
val Kirmizi = Color(0xFFE5533D)
val Turuncu = Color(0xFFF59B23)
val Sari = Color(0xFFFFCB3D)
val Mavi = Color(0xFF3FA7E0)
val Bej = Color(0xFFCDB489)

/** Bir rengin koyu tonu (butonlarin alt kenari icin) */
fun koyu(renk: Color) = Color(renk.red * 0.72f, renk.green * 0.72f, renk.blue * 0.72f)

/** Tombul, alt kenari koyu "3 boyutlu" buton */
@Composable
fun TatliButon(
    yazi: String,
    renk: Color,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
    yaziBoyutu: Int = 19,
    onClick: () -> Unit
) {
    val govde = if (aktif) renk else Color(0xFFB5B5B5)
    val sekil = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(sekil)
            .background(koyu(govde))          // alttaki koyu kenar
            .clickable(enabled = aktif) { onClick() }
            .padding(bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clip(sekil).background(govde),
            contentAlignment = Alignment.Center
        ) {
            Text(yazi, fontSize = yaziBoyutu.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}

/** Tam genislikte buyuk buton */
@Composable
fun BuyukButon(yazi: String, renk: Color = Mavi, onClick: () -> Unit) {
    TatliButon(yazi, renk, Modifier.fillMaxWidth().height(62.dp), onClick = onClick)
}

/** Krem rengi, kahverengi cerceveli kutu */
@Composable
fun Kutu(modifier: Modifier = Modifier, icerik: @Composable ColumnScope.() -> Unit) {
    val sekil = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .background(Krem, sekil)
            .border(5.dp, Kahve, sekil)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = icerik
    )
}

/** Tahta tabela gorunumlu baslik */
@Composable
fun Tabela(yazi: String, boyut: Int = 26) {
    val sekil = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Kahve, sekil)
            .border(4.dp, KoyuKahve, sekil)
            .padding(vertical = 14.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(yazi, fontSize = boyut.sp, fontWeight = FontWeight.Black, color = Krem, textAlign = TextAlign.Center)
    }
}

/** Hangi ekran gosterilecek, buna karar verir */
@Composable
fun Uygulama(vm: OyunViewModel) {
    // Telefonun geri tusu: ana ekran disinda her yerden ana ekrana doner
    BackHandler(enabled = vm.ekran != Ekran.ANA) { vm.ekran = Ekran.ANA }

    when (vm.ekran) {
        Ekran.ANA -> AnaEkran(vm)
        Ekran.NASIL_OYNANIR -> NasilOynanirEkrani(vm)
        Ekran.AYARLAR -> AyarlarEkrani(vm)
        Ekran.HAZIR -> HazirEkrani(vm)
        Ekran.OYUN -> OyunEkrani(vm)
        Ekran.TUR_SONU -> TurSonuEkrani(vm)
        Ekran.OYUN_SONU -> OyunSonuEkrani(vm)
        Ekran.SKORLAR -> SkorlarEkrani(vm)
    }
}

// ---------------------------------------------------------------
// 5) EKRANLAR
// ---------------------------------------------------------------

@Composable
fun AnaEkran(vm: OyunViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🤫", fontSize = 72.sp)
        Spacer(Modifier.height(8.dp))
        Tabela("YASAK KELİME", 34)
        Spacer(Modifier.height(10.dp))
        Text("Anlat ama o kelimeleri söyleme!", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = KoyuKahve)
        Spacer(Modifier.height(36.dp))
        Kutu(Modifier.fillMaxWidth()) {
            BuyukButon("▶  OYNA", Yesil) { vm.ekran = Ekran.AYARLAR }
            Spacer(Modifier.height(14.dp))
            BuyukButon("📖  NASIL OYNANIR?", Turuncu) { vm.ekran = Ekran.NASIL_OYNANIR }
            Spacer(Modifier.height(14.dp))
            BuyukButon("🏆  SKORLAR", Mavi) { vm.ekran = Ekran.SKORLAR }
        }
    }
}

@Composable
fun NasilOynanirEkrani(vm: OyunViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Tabela("📖 Nasıl Oynanır?")
        Spacer(Modifier.height(14.dp))
        val kurallar = listOf(
            "1. İki takım olun. Telefon anlatan kişide durur.",
            "2. Anlatıcı, ekrandaki büyük kelimeyi takımına anlatır.",
            "3. Altındaki 5 yasak kelimeyi söyleyemez.",
            "4. Takım bilirse DOĞRU'ya basın: +1 puan.",
            "5. Yasak kelime söylenirse TABU'ya basın: -1 puan.",
            "6. Zor kelimeyi PAS ile geçebilirsiniz (hakkınız sınırlı).",
            "7. Süre bitince sıra diğer takıma geçer.",
            "8. Bütün turlar bitince en çok puanı olan takım kazanır."
        )
        Kutu(Modifier.fillMaxWidth().weight(1f)) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                kurallar.forEach {
                    Text(it, fontSize = 17.sp, color = KoyuKahve, modifier = Modifier.padding(vertical = 7.dp))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        BuyukButon("GERİ", Kirmizi) { vm.ekran = Ekran.ANA }
    }
}

/** Ayarlarda secenek satiri: secili olan yesil, digerleri bej */
@Composable
fun SecenekSatiri(baslik: String, secenekler: List<Int>, secili: Int, birim: String, sec: (Int) -> Unit) {
    Text(baslik, fontSize = 17.sp, fontWeight = FontWeight.Black, color = KoyuKahve, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        secenekler.forEach { deger ->
            TatliButon(
                yazi = "$deger$birim",
                renk = if (deger == secili) Yesil else Bej,
                modifier = Modifier.weight(1f).height(50.dp),
                yaziBoyutu = 17
            ) { sec(deger) }
            Spacer(Modifier.width(8.dp))
        }
    }
    Spacer(Modifier.height(18.dp))
}

@Composable
fun AyarlarEkrani(vm: OyunViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())
    ) {
        Tabela("⚙️ Oyun Ayarları")
        Spacer(Modifier.height(14.dp))
        Kutu(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = vm.takim1,
                onValueChange = { vm.takim1 = it },
                label = { Text("1. takımın adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = vm.takim2,
                onValueChange = { vm.takim2 = it },
                label = { Text("2. takımın adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(18.dp))
            SecenekSatiri("⏰ Tur süresi", listOf(30, 60, 90), vm.turSuresi, " sn") { vm.turSuresi = it }
            SecenekSatiri("⏭ Pas hakkı", listOf(1, 3, 5), vm.pasHakki, "") { vm.pasHakki = it }
            SecenekSatiri("🔁 Takım başına tur", listOf(1, 3, 5), vm.turSayisi, "") { vm.turSayisi = it }
        }
        Spacer(Modifier.height(14.dp))
        BuyukButon("OYUNU BAŞLAT", Yesil) { vm.oyunuBaslat() }
        Spacer(Modifier.height(12.dp))
        BuyukButon("GERİ", Kirmizi) { vm.ekran = Ekran.ANA }
    }
}

/** Skor tablosu: iki takimin puani yan yana */
@Composable
fun SkorTablosu(vm: OyunViewModel) {
    Kutu(Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(vm.takim1, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = KoyuKahve)
                Text("${vm.puan1}", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Mavi)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(vm.takim2, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = KoyuKahve)
                Text("${vm.puan2}", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Turuncu)
            }
        }
    }
}

@Composable
fun HazirEkrani(vm: OyunViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SkorTablosu(vm)
        Spacer(Modifier.height(24.dp))
        Kutu(Modifier.fillMaxWidth()) {
            Text("Sıra sizde", fontSize = 18.sp, color = Kahve, fontWeight = FontWeight.Bold)
            Text(vm.aktifTakimAdi, fontSize = 34.sp, fontWeight = FontWeight.Black, color = KoyuKahve, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(
                "Telefonu anlatıcıya verin.\nHazır olunca Başla'ya basın.",
                fontSize = 16.sp, color = KoyuKahve, textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(24.dp))
        BuyukButon("▶  BAŞLA", Yesil) { vm.turuBaslat() }
    }
}

@Composable
fun OyunEkrani(vm: OyunViewModel) {
    // GERI SAYIM: her saniye kalan sureyi 1 azaltir, 0 olunca turu bitirir
    LaunchedEffect(Unit) {
        while (vm.kalanSure > 0) {
            delay(1000)
            vm.kalanSure--
        }
        vm.turuBitir()
    }

    val kart = vm.aktifKart
    val azKaldi = vm.kalanSure <= 10

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ust satir: takim adi - sure - tur puani
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(vm.aktifTakimAdi, fontSize = 18.sp, fontWeight = FontWeight.Black, color = KoyuKahve, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .background(if (azKaldi) Kirmizi else Sari, CircleShape)
                    .border(5.dp, KoyuKahve, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("${vm.kalanSure}", fontSize = 36.sp, fontWeight = FontWeight.Black, color = if (azKaldi) Color.White else KoyuKahve)
            }
            Text("Puan: ${vm.turPuani}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = KoyuKahve, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))

        // Kelime karti
        Kutu(Modifier.fillMaxWidth().weight(1f)) {
            Tabela(kart.kelime.uppercase(), 32)
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                kart.yasaklar.forEach { yasak ->
                    Text("🚫 $yasak", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Kirmizi)
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        // Butonlar
        Row(modifier = Modifier.fillMaxWidth()) {
            TatliButon("TABU", Kirmizi, Modifier.weight(1f).height(70.dp)) { vm.tabu() }
            Spacer(Modifier.width(8.dp))
            TatliButon("PAS (${vm.kalanPas})", Turuncu, Modifier.weight(1f).height(70.dp), aktif = vm.kalanPas > 0) { vm.pas() }
            Spacer(Modifier.width(8.dp))
            TatliButon("DOĞRU", Yesil, Modifier.weight(1f).height(70.dp)) { vm.dogru() }
        }
    }
}

@Composable
fun TurSonuEkrani(vm: OyunViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Tabela("⏰ Süre Bitti!", 30)
        Spacer(Modifier.height(18.dp))
        Kutu(Modifier.fillMaxWidth()) {
            Text(
                "${vm.aktifTakimAdi} bu turda ${vm.turPuani} puan aldı",
                fontSize = 19.sp, fontWeight = FontWeight.Bold, color = KoyuKahve, textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(18.dp))
        SkorTablosu(vm)
        Spacer(Modifier.height(24.dp))
        BuyukButon("DEVAM", Yesil) { vm.devamEt() }
    }
}

@Composable
fun OyunSonuEkrani(vm: OyunViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🏆", fontSize = 80.sp)
        Tabela(vm.kazananMetni, 28)
        Spacer(Modifier.height(18.dp))
        SkorTablosu(vm)
        Spacer(Modifier.height(24.dp))
        BuyukButon("TEKRAR OYNA", Yesil) { vm.oyunuBaslat() }
        Spacer(Modifier.height(12.dp))
        BuyukButon("ANA MENÜ", Mavi) { vm.ekran = Ekran.ANA }
    }
}

@Composable
fun SkorlarEkrani(vm: OyunViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Tabela("🏆 Skorlar")
        Spacer(Modifier.height(14.dp))
        if (vm.skorlar.isEmpty()) {
            Kutu(Modifier.fillMaxWidth()) {
                Text("Henüz oynanmış oyun yok.", fontSize = 17.sp, color = KoyuKahve)
            }
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(vm.skorlar) { skor ->
                    Kutu(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(
                            "${skor.takim1}  ${skor.puan1}  -  ${skor.puan2}  ${skor.takim2}",
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = KoyuKahve
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        BuyukButon("GERİ", Kirmizi) { vm.ekran = Ekran.ANA }
    }
}