package org.example;

import org.osgeo.proj4j.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Собирает KMZ для Google Earth: KML (doc.kml) + иконка (files/pin.png)
 * в одном ZIP-архиве. Имена entry и относительный путь к иконке —
 * то, на чём ломается 90% попыток; здесь они зафиксированы и проверяются.
 */
public final class KmzManager {

    // Имена внутри архива — фиксированы. Не параметризуйте их без нужды:
    // Google Earth при открытии KMZ первым читает именно doc.kml в корне.
    private static final String KML_ENTRY_NAME = "doc.kml";
    private static final String ICON_ENTRY_NAME = "files/pin.png";

    private final String placemarkName;
    private final double lon;   // долгота — в KML первой, это порядок KML, не широта
    private final double lat;
    private final double elevation;
    private final byte[] iconPng;   // PNG с прозрачностью, 64×64 или 128×128
    private final String description;

    public KmzManager(String placemarkName, double lon, double lat,
                      double elevation, byte[] iconPng, String description) {
        this.placemarkName = placemarkName;
        this.lon = lon;
        this.lat = lat;
        this.elevation = elevation;
        this.iconPng = iconPng;
        this.description = description;
    }

    private static long crc32(byte[] data) {
        CRC32 crc = new CRC32();
        crc.update(data);
        return crc.getValue();
    }

    /**
     * Экранирование ТОЛЬКО для текста вне CDATA (сейчас — <name>).
     */
    private static String xmlEscape(String s) {
        if (s == null) return "";
        // Порядок важен: & — первым, иначе &amp;amp; при повторном проходе.
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    //опредиляемся с иконкой
    public static byte[] getIconPng(Harakter harakter, Statys statys) {
        byte[] icon = new byte[0];
        try {
            if (harakter.equals(Harakter.BLINDAG) && statys.equals(Statys.PODAVLENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\blindag_podavlen.png"));
            } else if (harakter.equals(Harakter.BLINDAG) && statys.equals(Statys.YNICHTOGENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\blindag_ynichtogen.png"));
            } else if (harakter.equals(Harakter.PEHOTA) && statys.equals(Statys.VSKRUTA)) {
                icon = Files.readAllBytes(Path.of("Marks\\pehota.png"));
            } else if (harakter.equals(Harakter.PEHOTA) && statys.equals(Statys.PODAVLENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\pexota_podavlen.png"));
            } else if (harakter.equals(Harakter.PEHOTA) && statys.equals(Statys.YNICHTOGENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\pehota_ynichtogen.png"));
            } else if (harakter.equals(Harakter.TZBPLA) && statys.equals(Statys.VSKRUTA)) {
                icon = Files.readAllBytes(Path.of("Marks\\bpla.png"));
            } else if (harakter.equals(Harakter.TZBPLA) && statys.equals(Statys.PODAVLENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\bpla_podavlen.png"));
            } else if (harakter.equals(Harakter.TZBPLA) && statys.equals(Statys.YNICHTOGENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\bpla_ynichtogen.png"));
            } else if (harakter.equals(Harakter.MINOMET) && statys.equals(Statys.VSKRUTA)) {
                icon = Files.readAllBytes(Path.of("Marks\\minomet.png"));
            } else if (harakter.equals(Harakter.MINOMET) && statys.equals(Statys.PODAVLENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\minomet_podavlen.png"));
            } else if (harakter.equals(Harakter.MINOMET) && statys.equals(Statys.YNICHTOGENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\minomet_ynichtogen.png"));
            } else if (harakter.equals(Harakter.ARTA) && statys.equals(Statys.VSKRUTA)) {
                icon = Files.readAllBytes(Path.of("Marks\\arta.png"));
            } else if (harakter.equals(Harakter.ARTA) && statys.equals(Statys.PODAVLENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\arta_podavlen.png"));
            } else if (harakter.equals(Harakter.ARTA) && statys.equals(Statys.YNICHTOGENA)) {
                icon = Files.readAllBytes(Path.of("Marks\\arta_ynichtogen.png"));
            } else {
                icon = Files.readAllBytes(Path.of("Marks\\blindag.png"));
            }
        } catch (IOException e) {
            Logger.getLogger(KmzManager.class.getName()).info(e.getMessage());
        }
        return icon;
    }


    public static void maker(List<Cel> list) {
        // Иконка — с диска, один раз прочитали в память, дальше всё в потоке.
        byte[] icon;
        double[] bl;
        for (Cel cel : list) {
            icon = getIconPng(cel.getHar(), cel.getSta());
            bl = refactorXYtoBL(cel.getX(), cel.getY());
            KmzManager kmz = new KmzManager(
                    cel.getName(),   // название метки
                    bl[1],         // долгота — первой
                    bl[0],         // широта — второй
                    cel.getH(),               // высота, эллипсоидальная; 0 — не «уровень моря»
                    icon,
                    cel.getOpisanie());

            // Запись в файл — для проверки. В реальном коде — в response.getOutputStream().
            Path out = Path.of("Points\\" + cel.getName() + ".kmz");
            try (var fos = Files.newOutputStream(out)) {
                kmz.writeKmz(fos);
                System.out.println("KMZ записан: " + out.toAbsolutePath() + " (" + Files.size(out) + " байт)");
            } catch (Exception e) {
                Logger.getLogger(KmzManager.class.getName()).info(e.getMessage());
            }
        }
    }

    public static double[] refactorXYtoBL(double x, double y) {
// Создаем исходную и целевую системы координат
        CRSFactory factory = new CRSFactory();
        CoordinateReferenceSystem srcCRS = factory.createFromName("EPSG:28407");
        CoordinateReferenceSystem dstCRS = factory.createFromName("EPSG:4326");

        // Создаем объект для преобразования координат
        CoordinateTransformFactory ctFactory = new CoordinateTransformFactory();
        CoordinateTransform transform = ctFactory.createTransform(srcCRS, dstCRS);

        // Преобразуем координаты
        //сначала вводим долготу потом широту
        ProjCoordinate srcCoord = new ProjCoordinate(y, x);
        ProjCoordinate dstCoord = new ProjCoordinate();
        transform.transform(srcCoord, dstCoord);

        // Выводим результат(наоборот x->y)
        //System.out.println("Преобразованные координаты: " + dstCoord.x + ", " + dstCoord.y);
        //возвращаем масив b, l
        return new double[]{dstCoord.y, dstCoord.x};
    }

    /**
     * Пишет готовый KMZ в поток. Не создаёт временных файлов — всё в памяти.
     * Порядок entry не важен для ZIP, но важен для читающего: doc.kml кладём
     * первым — Earth читает его сразу и не ждёт распаковки всего архива.
     */
    public void writeKmz(OutputStream out) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(out)) {

            // --- KML: STORED, значит размер/CRC задаём сами, ДО putNextEntry ---
            byte[] kml = kmlBytes();                       // 1) собрали в память ОДИН раз
            ZipEntry kmlEntry = new ZipEntry(KML_ENTRY_NAME);
            kmlEntry.setMethod(ZipEntry.STORED);
            kmlEntry.setSize(kml.length);                  // 2) размер = фактическая длина байт
            kmlEntry.setCompressedSize(kml.length);        // 3) STORED: сжатый == несжатый
            kmlEntry.setCrc(crc32(kml));                   // 4) CRC-32 по тем же байтам
            zos.putNextEntry(kmlEntry);
            zos.write(kml);
            zos.closeEntry();

            // --- иконка: как было, DEFLATED, ничего считать не нужно ---
            ZipEntry iconEntry = new ZipEntry(ICON_ENTRY_NAME);
            iconEntry.setMethod(ZipEntry.DEFLATED);
            zos.putNextEntry(iconEntry);
            zos.write(iconPng);
            zos.closeEntry();
        }
    }

    /**
     * Собирает KML в памяти — без записи на диск. Кодировка UTF-8 обязательна.
     */
    private byte[] kmlBytes() {
        // Описание вставляем как отдельный блок — только если оно непустое.
        // Пустой <description></description> Earth показывает как пустую белую
        // карточку при клике; не вставлять его вовсе — чище и предсказуемее.
        String descBlock = (description == null || description.isEmpty())
                ? ""
                : "      <description><![CDATA[" + description + "]]></description>\n";

        String kml = String.format(Locale.US,
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<kml xmlns=\"http://www.opengis.net/kml/2.2\">\n" +
                        "  <Document>\n" +
                        "    <Style id=\"pin\">\n" +
                        "      <IconStyle>\n" +
                        "        <scale>1.1</scale>\n" +
                        "        <Icon><href>files/pin.png</href></Icon>\n" +
                        "      </IconStyle>\n" +
                        "    </Style>\n" +
                        "    <Placemark>\n" +
                        "      <name>%s</name>\n" +
                        "%s" +                                  // ← descBlock, уже с отступом
                        "      <styleUrl>#pin</styleUrl>\n" +
                        "      <Point><coordinates>%.6f,%.6f,%.1f</coordinates></Point>\n" +
                        "    </Placemark>\n" +
                        "  </Document>\n" +
                        "</kml>\n",
                xmlEscape(placemarkName),   // имя тоже экранируем — см. ниже
                descBlock,
                lon, lat, elevation);
        return kml.getBytes(StandardCharsets.UTF_8);
    }
}