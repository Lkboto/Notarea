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
