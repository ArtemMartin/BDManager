package org.example;

import java.util.Scanner;

public class Cel {
    String name;
    Harakter harakter;
    Statys statys;
    int x;
    int y;
    int h;
    String opisanie;

    public Cel(String name, Harakter harakter, Statys statys, int x, int y, int h, String opisanie) {
        this.name = name;
        this.harakter = harakter;
        this.statys = statys;
        this.x = x;
        this.y = y;
        this.h = h;
        this.opisanie = opisanie;
    }

    public Cel() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("name: ");
        name = scanner.nextLine();
        harakter = getHarakter();
        statys = getStatys();
        System.out.print("X: ");
        x = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Y: ");
        y = scanner.nextInt();
        scanner.nextLine();
        System.out.print("h: ");
        h = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Описание: ");
        opisanie = scanner.nextLine();
    }

    public Cel(String name) {
        this.name = name;
        Scanner scanner = new Scanner(System.in);
        harakter = getHarakter();
        statys = getStatys();
        System.out.print("X: ");
        x = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Y: ");
        y = scanner.nextInt();
        scanner.nextLine();
        System.out.print("h: ");
        h = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Описание: ");
        opisanie = scanner.nextLine();
    }

    public static Statys getStatys() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Статус цели-> VSKRUTA - 0, PODAVLENA - 1, YNICHTOGENA - 2: ");
        int i = scanner.nextInt();
        scanner.nextLine();
        return switch (i) {
            case 1 -> Statys.PODAVLENA;
            case 2 -> Statys.YNICHTOGENA;
            default -> Statys.VSKRUTA;
        };
    }

    public static Harakter getHarakter() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Характер-> BLINDAG - 0, PEHOTA - 1, MINOMET - 2, ARTA - 3, TZBPLA - 4: ");
        int i = scanner.nextInt();
        scanner.nextLine();
        return switch (i) {
            case 1 -> Harakter.PEHOTA;
            case 2 -> Harakter.MINOMET;
            case 3 -> Harakter.ARTA;
            case 4 -> Harakter.TZBPLA;
            default -> Harakter.BLINDAG;
        };
    }

    public String getName() {
        return name;
    }

    public Harakter getHar() {
        return harakter;
    }

    public Statys getSta() {
        return statys;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getH() {
        return h;
    }

    public String getOpisanie() {
        return opisanie;
    }

    @Override
    public String toString() {
        return "Cel - > " +
                "name = " + name  +'\n'+
                "harakter = " + harakter + '\n' +
                "statys = " + statys + '\n' +
                "x = " + x + '\n' +
                "y = " + y + '\n' +
                "h = " + h + '\n' +
                "opisanie = " + opisanie;
    }
}
