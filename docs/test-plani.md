# Güncel test planı

Framework bazlı kaynak durum tablosu: [48 senaryo durumu](scenario-status.md).

| Alan | Selenium | Karate | Beklenen |
|---|---|---|---|
| TC-001 ana sayfa | Uygulandı | Uygulandı | Sayfa ve temel element kontrolleri |
| TC-002 navigasyon | Uygulandı | Uygulandı | Logoyla ana sayfaya dönüş |
| TC-003 kategori menüsü | Uygulandı | Uygulandı | Görünür alt kategoriden doğru listeye geçiş |
| TC-005 arama | Uygulandı | Uygulandı | URL sorgusu, başlık, ürün kartları ve örnek uygunluk kontrolü |
| TC-006 Enter ile arama | Uygulandı | Planlı | Klavye sorgusu, doğru sonuç yolu, başlık, kartlar ve hata kontrolü |
| TC-008 sonuçsuz arama | Uygulandı | Planlı | Boş sonuç mesajı ve sorgu; kartlar varsa öneri açıklaması ve başlıklarda sorgu yokluğu |
| TC-009 Türkçe karakterli arama | Uygulandı | Planlı | Üç örnek: çanta, gözlük, şarj cihazı; URL, arama alanı, başlık ve sonuç kartları |
| TC-024 ürün detay | Uygulandı | Planlı | Kimlik/ad eşleşmesi, yüklenmiş görsel ve pozitif fiyat |
| TC-010 sorgu değiştirme | Uygulandı | Planlı | Yeni URL/alan/başlık, eski sorgunun temizlenmesi ve örnek ürün uygunluğu |
| Fiyat/ürün yardımcıları | 5 birim testi | Ayrı kapsam | Tarayıcı açmadan yardımcı kod doğrulaması |
| Arama sorgusu yardımcıları | 6 birim testi | Ayrı kapsam | UTF-8, boşluk kodlaması, hatalı veya yinelenen sorgu, Türkçe büyük/küçük harf ve diakritik doğrulaması |
| Hata görüntüsü/cleanup | 6 birim testi | Ayrı kapsam | Screenshot ekleme sırası, capture/attach/quit hata politikası |

Selenium 9 uygulanmış / 39 planlı (11 veri çalıştırması); Karate 4 uygulanmış / 44 planlı. Diğer senaryoların test tasarımları hazırdır; uygulanmış sayılmaz. Çalıştırma komutları ana README.md dosyasındadır.

CI: birim testleri, Cucumber dry-run ve yerel HTML fixture üzerinde headless Karate testi. Canlı Trendyol adımları ayrıca elle seçilir. Güncel PR koşusunda canlı adımlar çalışmamıştır. HTML raporları ve GitHub Pages rapor yayını vardır; SQL logger güncel kaynakta bulunmaz.

Trendyol login ve Samsung S20 alışveriş akışı kapsamda değildir. Bağımsız API projesinde 9 senaryo, DataProvider ile 18 regresyon çalıştırması ve TestNG smoke/regression XML suite seçimi uygulandı. API CI job ve artifact mevcuttur; güncel kapsamın kanıtları api-tests/README.md ve roadmap.md dosyalarında izlenir.

Playwright SearchSmokeTest standart CI içinde yerel HTML üzerinde çalışır ve ayrı playwright-test-reports artifact'i üretir. HomePageIT canlı TC-001 testini açık seçimle çalıştırır. 9 Kasım canlı koşusunda HTTP 403 alındı; başarılı canlı sonuç bekleniyor. [Kanıt](evidence/playwright-tc001.md). Üç job'ın da doğrulanmış başarılı CI kapsamı: [6 Kasım kaydı](evidence/ci-2026-11-06.md).
