package org.example;

import org.osgeo.proj4j.*;

public class Wgs84ToGaussKruger {

    public static double[] maker(double b, double l) {
        // Создаем исходную и целевую системы координат
        CRSFactory factory = new CRSFactory();
        CoordinateReferenceSystem srcCRS = factory.createFromName("EPSG:4326"); //если нужно наоборот меняем местами
        CoordinateReferenceSystem dstCRS = factory.createFromName("EPSG:28407");

        // Создаем объект для преобразования координат
        CoordinateTransformFactory ctFactory = new CoordinateTransformFactory();
        CoordinateTransform transform = ctFactory.createTransform(srcCRS, dstCRS);

        // Преобразуем координаты
        //сначала вводим долготу потом широту
        ProjCoordinate srcCoord = new ProjCoordinate(l, b);
        ProjCoordinate dstCoord = new ProjCoordinate();
        transform.transform(srcCoord, dstCoord);

        // Выводим результат(наоборот x->y)
        //System.out.println("Преобразованные координаты: " + dstCoord.x + ", " + dstCoord.y);
        //возвращаем масив b, l

        // dst.x — востание (с номером зоны), dst.y — северное расстояние от экватора
//        System.out.printf("X (востание): %.2f м%n", dstCoord.y);
//        System.out.printf("Y (северное): %.2f м%n", dstCoord.x);
        return new double[]{dstCoord.y, dstCoord.x};
    }
}
