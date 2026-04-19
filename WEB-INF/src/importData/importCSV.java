package importData;

import dao.DepositDAO;
import dto.Deposit;

import java.io.BufferedReader;
import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.Date;

public class importCSV {
    public static void main(String[] args) {
        String csvFile = "deposit.csv";

        // Initialisation du DAO
        DepositDAO dao = new DepositDAO();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");

        System.out.println("Début de l'importation depuis : " + csvFile);

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            int count = 0;

            // Lecture ligne par ligne
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] values = line.split(",");

                int id = Integer.parseInt(values[0].trim());
                int userId = Integer.parseInt(values[1].trim());
                int pointId = Integer.parseInt(values[2].trim());
                int wasteTypeId = Integer.parseInt(values[3].trim());

                double poids = Double.parseDouble(values[4].trim());

                Date dateDepot = sdf.parse(values[5].trim());

                boolean collecte = Boolean.parseBoolean(values[6].trim());

                Deposit deposit = new Deposit();
                deposit.setId(id);
                deposit.setUserid(userId);
                deposit.setPointid(pointId);
                deposit.setWastetypeid(wasteTypeId);
                deposit.setPoids(poids);

                deposit.setDateDepot(dateDepot);
                deposit.setCollecte(collecte);

                dao.save(deposit);

                count++;
                System.out.println("Ligne " + count + " importée (ID: " + id + ")");
            }

            System.out.println("Terminé ! " + count + " dépôts ont été importés avec succès.");

        } catch (java.io.FileNotFoundException e) {
            System.err.println("Erreur : Le fichier '" + csvFile + "' est introuvable à la racine du projet.");
        } catch (java.text.ParseException e) {
            System.err.println("Erreur de format de date : assurez-vous d'utiliser yyyy/MM/dd HH:mm:ss");
        } catch (Exception e) {
            System.err.println("Une erreur est survenue lors de l'import : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
