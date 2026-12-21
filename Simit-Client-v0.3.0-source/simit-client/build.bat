@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle bulunamadi. Once Gradle 9.2 veya uyumlu bir surum kurup PATH'e ekle.
  echo Ardindan bu dosyayi yeniden calistir.
  pause
  exit /b 1
)
where java >nul 2>nul
if errorlevel 1 (
  echo Java bulunamadi. JDK 21 kurulu olmali.
  pause
  exit /b 1
)
gradle build
if errorlevel 1 (
  echo Derleme basarisiz. Gradle hata mesajlarini kontrol et.
  pause
  exit /b 1
)
echo.
echo Derleme tamamlandi. JAR dosyasi build\libs klasorunde.
pause
