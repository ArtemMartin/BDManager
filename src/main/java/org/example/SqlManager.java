package org.example;

import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class SqlManager {

    public Connection getConnection() throws SQLException {
        // 1. Строка подключения
        String url = "jdbc:mysql://localhost:5059/bd_celi?serverTimezone=UTC&characterEncoding=UTF-8";
        String user = "artem";
        String password = "95123@Arsen";
        return DriverManager.getConnection(url, user, password);
    }

    //изменить  статус цели
    public int updateStatys() {
        int result;
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ввести имя цели: ");
        String name = scanner.nextLine();
        System.out.print("Ввести статус цели: ");
        Statys statys = Cel.getStatys();
        String strSQL = "UPDATE celi SET statys=? WHERE name=?";
        try (Connection conn = getConnection(); PreparedStatement pres = conn.prepareStatement(strSQL)) {
            pres.setString(1, statys.toString());
            pres.setString(2, name);
            result = pres.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    //изменить характер и статус цели
    public int updateHarakterStatys() {
        int result;
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ввести имя цели: ");
        String name = scanner.nextLine();
        System.out.print("Ввести характер цели: ");
        Harakter harakter = Cel.getHarakter();
        System.out.print("Ввести статус цели: ");
        Statys statys = Cel.getStatys();
        String strSQL = "UPDATE celi SET harakter=?, statys=? WHERE name=?";
        try (Connection conn = getConnection(); PreparedStatement pres = conn.prepareStatement(strSQL)) {
            pres.setString(1, harakter.toString());
            pres.setString(2, statys.toString());
            pres.setString(3, name);
            result = pres.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    //обновить описание цели
    public int updateCelOpisanie() {
        int result;
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.print("Ввести имя цели: ");
        String name = scanner.nextLine();
        System.out.print("Ввести описание: ");
        String opisanie = scanner.nextLine();
        String strSQL = "UPDATE celi SET opisanie=CONCAT(COALESCE(opisanie,''),' ',\n?) WHERE name=?";
        try (Connection conn = getConnection(); PreparedStatement pres = conn.prepareStatement(strSQL)) {
            pres.setString(1, opisanie);
            pres.setString(2, name);
            result = pres.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return result;
    }


    //здесь будем генерить номер цели
    public int addCel() {
        String sql = "SELECT name FROM celi";
        String insertSql = "INSERT celi(name,harakter,statys,x,y,h,opisanie) VALUES(?,?,?,?,?,?,?)";
        int result = 0;
        List<String> lisNames = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery();
             PreparedStatement preparedStatement = conn.prepareStatement(insertSql)) {
            while (rs.next()) {
                lisNames.add(rs.getString("name"));
            }
            //сгенерить номер
            String name = getNameCeli(lisNames);
            Cel cel = new Cel(name);

            preparedStatement.setString(1, cel.getName());
            preparedStatement.setString(2, String.valueOf(cel.harakter));
            preparedStatement.setString(3, String.valueOf(cel.statys));
            preparedStatement.setInt(4, cel.getX());
            preparedStatement.setInt(5, cel.getY());
            preparedStatement.setInt(6, cel.getH());
            preparedStatement.setString(7, cel.getOpisanie());

            result = preparedStatement.executeUpdate();
            System.out.println("Номер новой цели: " + name);
        } catch (SQLException e) {
            Logger.getLogger(SqlManager.class.getName()).info(e.getMessage());
        }
        return result;
    }

    public String getNameCeli(List<String> names) {
        String name;
        boolean c = false;
        do {
            Random random = new Random();
            char a = (char) ('A' + random.nextInt(26));
            int b = random.nextInt(1000);
            name = a + String.format("%03d", b);

            for (String n : names) {
                if (name.equals(n)) {
                    c = true;
                    break;
                }
            }
        } while (c);
        return name;
    }

    //получить цель
    public void getCel() {
        int result;
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ввести имя цели: ");
        String name = scanner.nextLine();
        String strSQL = "SELECT name,harakter,statys,x,y,h,opisanie FROM celi WHERE name=? LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement pres = conn.prepareStatement(strSQL)) {
            pres.setString(1, name);
            try (ResultSet rs = pres.executeQuery()) {
                if (rs.next()) {
                    Cel cel = new Cel(rs.getString(1),
                            Harakter.getHaracter(rs.getString(2)),
                            Statys.getStatys(rs.getString(3)),
                            rs.getInt(4),
                            rs.getInt(5),
                            rs.getInt(6),
                            rs.getString(7));
                    System.out.println(cel);
                }
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int deletCel() {
        int result;
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ввести имя цели для удаления: ");
        String name = scanner.nextLine();
        String strSQL = "DELETE FROM celi WHERE name=?";
        try (Connection conn = getConnection(); PreparedStatement pres = conn.prepareStatement(strSQL)) {
            pres.setString(1, name);
            result = pres.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public int updateCel() {
        int result;
        Cel cel = new Cel();
        String strSQL = "UPDATE celi SET harakter=?, statys=?, x=?, y=?, h=?, opisanie=CONCAT(COALESCE(opisanie,''),' ',\n?) WHERE name=?";
        try (Connection conn = getConnection(); PreparedStatement pres = conn.prepareStatement(strSQL)) {
            pres.setString(1, String.valueOf(cel.harakter));
            pres.setString(2, String.valueOf(cel.statys));
            pres.setInt(3, cel.getX());
            pres.setInt(4, cel.getY());
            pres.setInt(5, cel.getH());
            pres.setString(6, cel.getOpisanie());
            pres.setString(7, cel.getName());
            result = pres.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public void addCells() {
        List<Cel> listCels = CreateListCeli.getListCels();
        String insertSql = "INSERT IGNORE INTO celi(name,harakter,statys,x,y,h,opisanie) VALUES(?,?,?,?,?,?,?)";
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(insertSql)) {
            assert listCels != null;
            for (Cel cel : listCels) {
                preparedStatement.setString(1, cel.getName());
                preparedStatement.setString(2, String.valueOf(cel.harakter));
                preparedStatement.setString(3, String.valueOf(cel.statys));
                preparedStatement.setInt(4, cel.getX());
                preparedStatement.setInt(5, cel.getY());
                preparedStatement.setInt(6, cel.getH());
                preparedStatement.setString(7, cel.getOpisanie());

                preparedStatement.addBatch();//добавляем в пакет
            }
            int[] results = preparedStatement.executeBatch();//выполняем весь пакет одним вызовом
            int insertedCount = 0;
            for (int result : results) {
                if (result >= 0) insertedCount += result;
            }
            System.out.println("Добавлено строк: " + insertedCount);
            //выводим список совпадения имён
            proverkaSovpadeni(listCels, connection);
        } catch (SQLException e) {
            Logger.getLogger(SqlManager.class.getName()).info(e.getMessage());
        }

    }

    public void proverkaSovpadeni(List<Cel> listCels, Connection connection) {
        // names — список имён из вашего List<Cel>, которые вы собираетесь вставить
        List<String> names = listCels.stream().map(Cel::getName).toList();

        // Строим один SELECT: WHERE name IN (?, ?, ?, ...)
        // Плейсхолдеров — столько же, сколько имён. Не «один ? и строка через запятую».
        String placeholders = names.stream().map(n -> "?").collect(Collectors.joining(","));
        String sql = "SELECT name FROM celi WHERE name IN (" + placeholders + ")";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < names.size(); i++) {
                ps.setString(i + 1, names.get(i)); // индексация с 1
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<String> alreadyExist = new ArrayList<>();
                while (rs.next()) {
                    alreadyExist.add(rs.getString("name")); // ← вот они, имена
                }
                // alreadyExist — это и есть «имена объектов, для которых будет совпадение»
                System.out.println("Имена объектов, для которых найдено совпадение:");
                for (String name : alreadyExist) {
                    System.out.print(name + " ");
                }
                System.out.println();
            }
        } catch (SQLException e) {
            Logger.getLogger(SqlManager.class.getName()).info(e.getMessage());
        }
    }

    //получить БД в виде списка объектов
    public List<Cel> getListCels() {
        List<Cel> list = new ArrayList<>();
        String sql = "SELECT * FROM celi";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Cel(rs.getString(1),
                        Harakter.getHaracter(rs.getString(2)),
                        Statys.getStatys(rs.getString(3)),
                        rs.getInt(4),
                        rs.getInt(5),
                        rs.getInt(6),
                        rs.getString(7)));
            }
        } catch (SQLException e) {
            Logger.getLogger(SqlManager.class.getName()).info(e.getMessage());
        }
        return list;
    }


}
