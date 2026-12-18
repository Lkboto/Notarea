# Rendimiento

Objetivos (APK de release en el Moto g14):

| Métrica | Objetivo |
|---|---|
| Tamaño del APK | < 5 MB |
| RAM en primer plano (PSS total) | < 60 MB |
| Arranque en frío (TotalTime) | < 1000 ms |

## Cómo se mide

```
adb install -r app-release.apk
adb shell am force-stop io.github.lkboto.notarea
adb shell am start -W -n io.github.lkboto.notarea/.MainActivity     # TotalTime; repetir 5 veces y anotar la mediana
adb shell dumpsys meminfo io.github.lkboto.notarea                  # línea TOTAL PSS, con la app en primer plano
```

El tamaño es el del fichero `app/build/outputs/apk/release/*.apk`.

## Resultados

Solo cifras medidas de verdad. «Pendiente» = aún no medido.

| Fase | Fecha | APK | PSS | Arranque en frío | Notas |
|---|---|---|---|---|---|
| 2 (base) | 2026-12-18 | 840 520 bytes (0,84 MB) | 28 987 KB (28,3 MB) | 302 ms (mediana de 5: 292, 297, 302, 348, 415) | Moto g14, Android 14. Solo pantalla con pestañas. Firma provisional con clave debug. |
