package org.example;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class KmlKmzManager {
    static List<KmlPoint> list;
    Scanner scanner = new Scanner(System.in);

    public KmlKmzManager() {
        System.out.print("kml - 0, kmz - 1:");
        int kmlkmz = scanner.nextInt();
        scanner.nextLine();
        String file;
        if (kmlkmz == 0) {
            System.out.print("File name KML: ");
            file = scanner.nextLine();
            try {
                list = KmlReader.readFromFile(Path.of(file));
            } catch (IOException e) {
                Logger.getLogger(Main.class.getName()).info(e.getMessage());
            }
        } else {
            System.out.print("File name KMZ: ");
            file = scanner.nextLine();
            try {
                list = KmlReader.readFromKmz(Path.of(file));
            } catch (IOException e) {
                Logger.getLogger(Main.class.getName()).info(e.getMessage());
            }
        }
        otseiatMysor();
        preobrWGStoGK();
    }

    public void otseiatMysor() {
        list.removeIf(point -> point.elevation == 0.0);
    }

    public void preobrWGStoGK() {
        Iterator<KmlPoint> iterator = list.iterator();
        double[] bl;
        while (iterator.hasNext()) {
            KmlPoint point = iterator.next();
            bl = Wgs84ToGaussKruger.maker(point.lat, point.lon);
            point.setLon(bl[0]);
            point.setLat(bl[1]);
        }
    }

    public void writeFile() {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("ZELI.txt"), StandardCharsets.UTF_8))) {
            for (KmlPoint point : list) {
                writer.write(point.name + ","
                        + Math.round(point.lon) + ","
                        + Math.round(point.lat) + ","
                        + Math.round(point.elevation) + '\n');
            }
            System.out.println("ZELI.txt записан успешно!!!");
        } catch (Exception e) {
            Logger.getLogger(KmlKmzManager.class.getName()).info(e.getMessage());
        }
    }

}
