package org.example;

public final class KmlPoint {
    public final String name;        // "" если <name> нет, не null
    public  double lon;         // долгота — в KML первой, читаем в этом порядке

    public void setLat(double lat) {
        this.lat = lat;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }

    public  double lat;         // широта
    public final double elevation;   // высота, 0.0 если в <coordinates> только две координаты
    public final int order;          // порядковый номер в файле — для отладки, не позиция в списке

    KmlPoint(String name, double lon, double lat, double elevation, int order) {
        this.name = name; this.lon = lon; this.lat = lat;
        this.elevation = elevation; this.order = order;
    }

    @Override
    public String toString() {
        return "KmlPoint{" +
                "name='" + name + '\'' +
                ", lon=" + lon +
                ", lat=" + lat +
                ", elevation=" + elevation +
                ", order=" + order +
                '}';
    }
}