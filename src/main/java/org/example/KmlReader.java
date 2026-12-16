package org.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class KmlReader {

    // Один шаблон на ВСЕ <coordinates> в файле — не на Placemark.
    // -?\\d+\\.?\\d*  : целое/дробное, с возможным минусом
    // (?:\\s*,\\s*)    : разделитель-запятая с возможными пробелами (KML это допускает)
    // \\s+             : разделитель между тройками — пробел/перенос (KML: тройки разделены пробелами)
    // Группа 1/2/3 — lon, lat, elevation (в KML именно в этом порядке).
    private static final Pattern COORDS = Pattern.compile(
            "(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*(?:,\\s*(-?\\d+(?:\\.\\d+)?))?");

    // <name> внутри Placemark, нежадный до закрывающего тега.
    private static final Pattern NAME = Pattern.compile("<name>\\s*(.*?)\\s*</name>", Pattern.DOTALL);

    // Открывающий тег Placemark — с учётом того, что атрибуты могут быть (id="...").
    private static final Pattern PLACEMARK = Pattern.compile("<Placemark\\b[^>]*>.*?</Placemark>", Pattern.DOTALL);

    /**
     * Читает KML из файла (не из KMZ). Возвращает по одной записи на каждую
     * точку-<Point> в файле — не на каждый <Placemark>.
     */
    public static List<KmlPoint> readFromFile(Path kmlFile) throws IOException {
        String text = Files.readString(kmlFile, StandardCharsets.UTF_8);
        return parseKml(text);
    }

    /**
     * Читает KML из KMZ: ищет в архиве entry "doc.kml" (в корне — как мы его
     * и клали), первый найденный читает как UTF-8 дальше тем же parseKml().
     * Если в KMZ doc.kml нет — пустой список, не исключение: вызывающий сам
     * решает, что делать.
     */
    public static List<KmlPoint> readFromKmz(Path kmzFile) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(kmzFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory() && "doc.kml".equals(entry.getName())) {
                    // KMZ у нас написан STORED для doc.kml — читается без распаковки-сжатия,
                    // но ZipInputStream это прячет: read() даёт уже распакованные байты.
                    String text = new String(zis.readAllBytes(), StandardCharsets.UTF_8);
                    return parseKml(text);
                }
            }
        }
        return List.of();   // doc.kml в архиве не было
    }

    /**
     * Разбор текста KML — единственный источник логики, оба входа сходятся сюда.
     */
    private static List<KmlPoint> parseKml(String text) {
        List<KmlPoint> out = new ArrayList<>();
        int pointOrder = 0;

        // 1) Режем на Placemark'и — но НЕ на координаты внутри них.
        Matcher pm = PLACEMARK.matcher(text);
        while (pm.find()) {
            String placemark = pm.group();

            // 2) Имя — один раз на Placemark, до цикла по точкам.
            //    Нежадный .*? + DOTALL: берёт до ПЕРВОГО </name>, а не до последнего.
            String name = "";
            Matcher nm = NAME.matcher(placemark);
            if (nm.find()) name = nm.group(1).trim();

            // 3) Внутри Placemark ищем ВСЕ <coordinates>, не первый.
            //    Matcher по подстроке placemark, а не по всему text — иначе
            //    координаты из соседних Placemark'ов утекут в текущий.
            Matcher cm = COORDS.matcher(placemark);
            while (cm.find()) {
                double lon = Double.parseDouble(cm.group(1));
                double lat = Double.parseDouble(cm.group(2));
                // group(3) может быть null — когда в <coordinates> только "lon,lat" без высоты.
                double elev = cm.group(3) == null ? 0.0 : Double.parseDouble(cm.group(3));
                out.add(new KmlPoint(name, lon, lat, elev, ++pointOrder));
            }
            // Если в Placemark <Point> нет вообще (например, <Polygon>) — он просто
            //            // не даст ни одной итерации цикла. Не ошибка, не «потерянная точка».
        }
        return out;
    }
}
