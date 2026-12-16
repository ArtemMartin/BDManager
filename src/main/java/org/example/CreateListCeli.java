package org.example;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class CreateListCeli {
    static Scanner scanner = new Scanner(System.in);

    public static List<Cel> getListCels() {
        String file = "ZELI.txt";
        System.out.print("Задать характер: ");
        Harakter harakter = Cel.getHarakter();
        System.out.print("Задать статус цели: ");
        Statys statys = Cel.getStatys();
        List<Cel> listCels = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            String[] mas;
            while ((line = reader.readLine()) != null) {
                mas = line.split(",");
                try {
                    listCels.add(new Cel(mas[0],
                            harakter,
                            statys,
                            Integer.parseInt(mas[1]),
                            Integer.parseInt(mas[2]),
                            Integer.parseInt(mas[3]),
                            ""));
                }catch(ArrayIndexOutOfBoundsException arrEx){
                    Logger.getLogger(CreateListCeli.class.getName()).info(arrEx.getMessage());
                }
            }
        } catch (IOException e) {
            Logger.getLogger(CreateListCeli.class.getName()).info(e.getMessage());
        }
        if (listCels.isEmpty()) {
            return null;
        } else {
            return listCels;
        }
    }
}
