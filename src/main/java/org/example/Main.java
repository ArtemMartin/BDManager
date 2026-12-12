package org.example;

import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int result;
        int vvod;
        while (true) {
            System.out.println("-----------МЕНЮ Менеджер БД------------");
            System.out.println("Добавть цели с файла ZELI.txt   - 0, Обновить цель по номеру - 1");
            System.out.println("Изменить характер и статус цели - 6, Изменить статус цели    - 7");
            System.out.println("Удалить цель по номеру          - 2, Добавть цель            - 3");
            System.out.println("Добавть описание к цели         - 4, Создать kmz из БД       - 5");
            System.out.println("Показать цель по номеру         - 8, EXIT                    - 9");
            System.out.println("--------------------------------------");
            System.out.print("ВВОД: ");
            vvod = scanner.nextInt();
            switch (vvod) {
                case 0:
                    new SqlManager().addCells();
                    break;
                case 1:
                    System.out.println("---Обновить цель---");
                    result = new SqlManager().updateCel();
                    if (result == 1) {
                        System.out.println("Обновление цели прошло успешно!!!");
                    } else {
                        System.out.println("Обновление цели Шляпа!!!");
                    }
                    break;
                case 2:
                    System.out.println("---Удалить цель---");
                    result = new SqlManager().deletCel();
                    if (result == 1) {
                        System.out.println("Удаление цели прошло успешно!!!");
                    } else {
                        System.out.println("Удаление цели Шляпа!!!");
                    }
                    break;
                case 3:
                    System.out.println("---Добавить цель---");
                    result = new SqlManager().addCel();
                    if (result == 1) {
                        System.out.println("Цель успешно добавлена!!!");
                    } else {
                        System.out.println("Добавление цели шляпа...");
                    }
                    break;
                case 4:
                    System.out.println("---Добавить описание---");
                    result = new SqlManager().updateCelOpisanie();
                    if (result == 1) {
                        System.out.println("Описание успешно добавлено!!!");
                    } else {
                        System.out.println("Добавление описания шляпа...");
                    }
                    break;
                case 5:
                    System.out.println("---Создать kmz из БД---");
                    KmzManager.maker(new SqlManager().getListCels());
                    break;
                case 6:
                    System.out.println("---Изменить характер и статус цели---");
                    result = new SqlManager().updateHarakterStatys();
                    if (result == 1) {
                        System.out.println("Характер и статус цели успешно изменено!!!");
                    } else {
                        System.out.println("Изменение характера и статуса шляпа...");
                    }
                    break;
                case 7:
                    System.out.println("---Изменить статус цели---");
                    result = new SqlManager().updateStatys();
                    if (result == 1) {
                        System.out.println("Статус цели успешно изменено!!!");
                    } else {
                        System.out.println("Изменение статуса шляпа...");
                    }
                    break;
                    case 8:
                    System.out.println("---Показать цель по номеру---");
                    new SqlManager().getCel();
                    break;

                case 9:
                    System.exit(0);
            }
        }
    }
}