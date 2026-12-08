# MuzikApp — Müzik Çalma Listesi ve Sanatçı Keşif Platformu

BLM22441 Web Tasarımı ve Programlama · 2026–2027 Güz · Dönem Projesi (Konu 17)

Kullanıcılar şarkı ve sanatçı arar, çalma listeleri oluşturur, listeleri paylaşır ve beğenir,
sanatçıları takip eder ve takip ettikleri sanatçılara göre önerilen listeleri görür.
Şarkı, albüm, sanatçı ve 30 saniyelik önizleme verileri **Deezer API**'sinden alınır.

**Canlı (yayında):** https://eminmuzikapp.duckdns.org
AWS EC2 (Ubuntu) üzerinde Docker ile yayınlanmıştır; HTTPS, Caddy ters proxy tarafından sağlanır.

## Gereksinim karşılama tablosu

| Gereksinim | Nerede |
|---|---|
| En az 5 tablo + ilişki | 6 tablo: `users`, `playlists`, `tracks`, `playlist_tracks`, `playlist_likes`, `artist_follows` (bkz. ER diyagramı) |
| Giriş / Kayıt | `POST /api/auth/register`, `POST /api/auth/login` (React) · `/login` formu (Thymeleaf) |
| CRUD | Çalma listesi: oluştur (POST), oku (GET), güncelle (PUT), sil (DELETE) · Yönetici: kullanıcı rolü güncelle / kullanıcı sil |
| Harici API | Deezer API — `service/DeezerClient.java` (Spring `RestClient`) |
| Gömülü + uzak arayüz | Thymeleaf: `/admin`, `/share/playlists/{id}`, `/login` · React: `/app/` |
| Java 19+ / Spring Boot 3.x | Java 21 hedefi, Spring Boot 3.5.7 |
| React + Node.js | `frontend/` (Vite + React 18) |
| MySQL | `application.properties` → `jdbc:mysql://…/muzikapp` |
| Güvenlik | Spring Security: BCrypt, oturum, CSRF, rol tabanlı yetki (`USER` / `ADMIN`), kaynak sahipliği kontrolü |
| Bulut | AWS EC2 (+ isteğe bağlı RDS) — bkz. [AWS'ye yayınlama](#awsye-yayınlama) |

## Mimari

```
Tarayıcı
 ├── /app/#/...        React SPA (static/app/ içinden sunulur)
 │      │  fetch + JSESSIONID çerezi + X-XSRF-TOKEN başlığı
 │      ▼
 ├── /api/**           @RestController  ──►  @Service  ──►  JpaRepository  ──►  MySQL
 │                                             │
 │                                             └──► DeezerClient ──► api.deezer.com
 └── /admin, /share,   @Controller (Thymeleaf şablonları, sunucu tarafında HTML)
     /login
```

**Katmanlar (`backend/src/main/java/com/muzikapp/`):**

| Paket | Görev |
|---|---|
| `entity` | JPA varlıkları (veritabanı tabloları) |
| `repository` | Spring Data JPA arayüzleri; SQL'i Spring üretir |
| `service` | İş mantığı, yetki kontrolü, `@Transactional` sınırları, Deezer istemcisi |
| `controller` | REST uç noktaları (`@RestController`) ve Thymeleaf sayfaları (`@Controller`) |
| `dto` | İstemciye giden/gelen veri biçimleri (Java `record`) ve doğrulama kuralları |
| `security` | `UserDetails` / `UserDetailsService` uygulamaları |
| `config` | `SecurityConfig` (filtre zinciri, BCrypt), `AdminSeeder` |
| `exception` | REST hatalarını `{"error": "..."}` JSON'una çeviren `@RestControllerAdvice` |

## Veritabanı (ER diyagramı)

```mermaid
erDiagram
    users ||--o{ playlists : "sahibi (owner_id)"
    users ||--o{ playlist_likes : beğenir
    users ||--o{ artist_follows : "takip eder"
    playlists ||--o{ playlist_tracks : içerir
    tracks ||--o{ playlist_tracks : "yer alır"
    playlists ||--o{ playlist_likes : "beğenilir"

    users {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar role
        datetime created_at
    }
    playlists {
        bigint id PK
        varchar name
        varchar description
        bit is_public
        bigint owner_id FK
        datetime created_at
    }
    tracks {
        bigint id PK
        bigint deezer_id UK
        varchar title
        varchar artist_name
        bigint deezer_artist_id
        varchar album_title
        varchar cover_url
        varchar preview_url
        int duration_sec
    }
    playlist_tracks {
        bigint id PK
        bigint playlist_id FK
        bigint track_id FK
        int position
        datetime added_at
    }
    playlist_likes {
        bigint id PK
        bigint user_id FK
        bigint playlist_id FK
        datetime created_at
    }
    artist_follows {
        bigint id PK
        bigint user_id FK
        bigint deezer_artist_id
        varchar artist_name
        varchar picture_url
        datetime created_at
    }
```

- **Bire-çok:** `users` → `playlists`
- **Çoka-çok:** `playlists` ↔ `tracks` (`playlist_tracks` ara tablosu, ek olarak sıra ve tarih tutar)
- **Çoka-çok:** `users` ↔ `playlists` (`playlist_likes`)

Tablolar ilk çalıştırmada Hibernate tarafından otomatik oluşturulur (`spring.jpa.hibernate.ddl-auto=update`).

## REST API

Tüm `/api/**` uç noktaları (`/api/auth/**` hariç) giriş gerektirir; aksi hâlde `401` döner.
Değiştiren isteklerde (`POST/PUT/DELETE`) `X-XSRF-TOKEN` başlığı zorunludur.

| Metot | Yol | Açıklama |
|---|---|---|
| POST | `/api/auth/register` | Kayıt + otomatik giriş |
| POST | `/api/auth/login` | Giriş |
| POST | `/api/auth/logout` | Çıkış |
| GET | `/api/auth/me` | Oturumdaki kullanıcı |
| GET | `/api/deezer/search?q=` | Şarkı ara |
| GET | `/api/deezer/search/artists?q=` | Sanatçı ara |
| GET | `/api/deezer/chart` | Popüler şarkılar |
| GET | `/api/deezer/artists/{id}` | Sanatçı + popüler şarkıları + benzer sanatçılar |
| GET | `/api/deezer/tracks/{id}` | Şarkı (güncel önizleme adresi) |
| GET | `/api/playlists/mine` · `/public` · `/liked` · `/recommended` | Liste kümeleri |
| GET | `/api/playlists/{id}` | Liste detayı |
| POST | `/api/playlists` | Liste oluştur |
| PUT | `/api/playlists/{id}` | Liste güncelle (yalnızca sahibi) |
| DELETE | `/api/playlists/{id}` | Liste sil (sahibi veya yönetici) |
| POST | `/api/playlists/{id}/tracks` | Şarkı ekle `{deezerTrackId}` |
| DELETE | `/api/playlists/{id}/tracks/{trackId}` | Şarkı çıkar |
| POST / DELETE | `/api/playlists/{id}/like` | Beğen / beğeniyi geri al |
| GET / POST | `/api/follows` | Takip listesi / takip et `{deezerArtistId}` |
| DELETE | `/api/follows/{deezerArtistId}` | Takibi bırak |

Thymeleaf sayfaları: `/login`, `/admin` (yalnızca `ADMIN`), `/share/playlists/{id}` (herkese açık).

## Yerel kurulum

**Gerekenler:** JDK 21+ (19+ yeterli), Maven 3.9+, Node.js 18+, MySQL 8.

### 1. Veritabanı bilgileri

Veritabanı `createDatabaseIfNotExist=true` sayesinde otomatik oluşturulur. Bağlantı bilgilerini
ortam değişkeni olarak verin (şifreyi dosyaya yazmayın):

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<MySQL şifreniz>"
```

İsteğe bağlı değişkenler: `DB_URL`, `PORT` (varsayılan 8080), `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `ADMIN_EMAIL`.

### 2. React arayüzünü derleyin

```powershell
cd frontend
npm install
npm run build      # çıktı: backend/src/main/resources/static/app/
```

### 3. Backend'i çalıştırın

```powershell
cd backend
mvn spring-boot:run
```

Tarayıcıda: <http://localhost:8080> (React) · <http://localhost:8080/admin> (yönetici paneli).

İlk açılışta yönetici hesabı oluşturulur. Varsayılan bilgiler `application.properties` içindeki
`app.admin.*` satırlarındadır. **Sunucuda mutlaka `ADMIN_PASSWORD` ortam değişkeniyle değiştirin.**

### Geliştirme modu (anlık yenileme)

Backend çalışırken ikinci bir terminalde:

```powershell
cd frontend
npm run dev        # http://localhost:5173/app/  (/api istekleri 8080'e yönlendirilir)
```

### Testler

```powershell
cd backend
mvn test
```

`ApiFlowTest`; kayıt, yanlış şifre, CRUD, şarkı ekleme, beğeni, takip/öneri, yetki (403), CSRF ve
paylaşım sayfasını uçtan uca test eder. Testler H2 bellek içi veritabanı kullanır ve Deezer'ı
taklit (mock) eder, MySQL veya internet gerektirmez.

## AWS'ye yayınlama

Uygulama tek bir JAR dosyası olarak çalışır (React dosyaları JAR'ın içindedir).

### 1. JAR'ı oluşturun (kendi bilgisayarınızda)

```powershell
cd frontend; npm run build; cd ../backend; mvn clean package
# çıktı: backend/target/muzikapp.jar
```

### 2. EC2 sunucusu

1. AWS Console → EC2 → **Launch instance**: Amazon Linux 2023, `t2.micro` / `t3.micro` (ücretsiz katman).
2. Key pair oluşturun (`.pem` dosyasını saklayın).
3. Security group: **SSH (22)** yalnızca kendi IP'niz, **HTTP (80)** herkese açık.

### 3. MySQL

İki seçenek:

- **Amazon RDS (önerilen):** RDS → Create database → MySQL 8, Free tier. Security group'ta 3306'yı
  yalnızca EC2'nin security group'una açın. `DB_URL` olarak RDS uç noktasını kullanın.
- **EC2 üzerinde MySQL:** `sudo dnf install -y mariadb105-server && sudo systemctl enable --now mariadb`
  (MariaDB, MySQL ile uyumludur) ardından bir kullanıcı oluşturun.

### 4. Uygulamayı kurun

```bash
# kendi bilgisayarınızdan
scp -i anahtar.pem backend/target/muzikapp.jar ec2-user@<EC2-IP>:~

# EC2 üzerinde
sudo dnf install -y java-21-amazon-corretto-headless
sudo mkdir -p /opt/muzikapp && sudo mv ~/muzikapp.jar /opt/muzikapp/
```

`/etc/systemd/system/muzikapp.service` dosyası:

```ini
[Unit]
Description=MuzikApp
After=network.target

[Service]
User=ec2-user
WorkingDirectory=/opt/muzikapp
Environment=PORT=8080
Environment=DB_URL=jdbc:mysql://<RDS-uç-noktası>:3306/muzikapp?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Istanbul
Environment=DB_USERNAME=<kullanıcı>
Environment=DB_PASSWORD=<şifre>
Environment=ADMIN_PASSWORD=<güçlü-bir-şifre>
ExecStart=/usr/bin/java -jar /opt/muzikapp/muzikapp.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now muzikapp
sudo journalctl -u muzikapp -f          # günlükleri izle
```

### 5. 80 portundan yayınlama

```bash
sudo dnf install -y nginx
sudo tee /etc/nginx/conf.d/muzikapp.conf > /dev/null <<'EOF'
server {
    listen 80;
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
EOF
sudo systemctl enable --now nginx
```

Uygulama artık `http://<EC2-genel-IP>` adresinde erişilebilir. Elastic IP atarsanız adres sabit kalır.

## Mimari notları ve sık sorulan teknik sorular

- **Bean nedir?** Spring'in oluşturup yönettiği nesne. `@Service`, `@RestController`, `@Component`
  sınıfları ve `SecurityConfig`'teki `@Bean` metotlarının dönüş değerleri bean'dir. Bağımlılıklar
  **constructor injection** ile verilir (ör. `PlaylistService` kurucusu).
- **Giriş nasıl çalışıyor?** `AuthController.authenticate` → `AuthenticationManager` →
  `AppUserDetailsService.loadUserByUsername` → BCrypt karşılaştırması → `SecurityContext` HTTP
  oturumuna kaydedilir → tarayıcı `JSESSIONID` çerezini taşır.
- **Yetki:** URL düzeyinde `SecurityConfig` (`/admin/**` → `ADMIN`, `/api/**` → giriş), kayıt
  düzeyinde `PlaylistService.findOwned / findReadable` (yalnızca liste sahibi düzenleyebilir; gizli
  listeler başkalarına 404 döner).
- **CSRF:** Spring token'ı `XSRF-TOKEN` çerezine yazar, React `api.js` içinde okuyup
  `X-XSRF-TOKEN` başlığıyla gönderir. Thymeleaf formlarına gizli alan otomatik eklenir.
- **React hook'ları:** `useState` (bileşen durumu), `useEffect` (veri yükleme, bağımlılık dizisi
  değişince tekrar çalışır; ör. `ArtistPage` → `[id]`), `useContext` (`useAuth`, `usePlayer`),
  `useRef` (`<audio>` elemanı), `useCallback` (context fonksiyonlarının gereksiz yeniden
  oluşmasını önler), React Router hook'ları `useParams`, `useNavigate`, `useSearchParams`.
- **Neden backend Deezer'a proxy oluyor?** Deezer tarayıcıdan gelen isteklere CORS izni vermez.
  Ayrıca istemci tek bir API ile konuşur.
- **Neden önizleme adresi veritabanından okunmuyor?** Deezer'ın önizleme adresleri imzalıdır ve
  birkaç saat sonra geçersiz olur. Oynatıcı her çalmada `/api/deezer/tracks/{id}` ile güncel adresi alır.
- **`@Transactional`:** Metottaki tüm veritabanı işlemleri tek işlemdir. Hata olursa hepsi geri
  alınır. Ayrıca entity'deki değişiklikler `save()` çağrılmadan kaydedilir (dirty checking, bkz. `update`).
- **`playlist_tracks` neden ayrı entity?** İlişkinin kendisinin ek alanları var (sıra, eklenme tarihi).
  Bu yüzden düz `@ManyToMany` yetmez.
