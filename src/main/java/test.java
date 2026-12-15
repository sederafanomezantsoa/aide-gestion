import model.*;

import java.util.ArrayList;
import java.util.List;

import dao.*;
import service.*;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
public class test {

    public static void main(String[] args) throws ClassNotFoundException, SQLException, UserException {
    	ServiceUtilisateur userService = new ServiceUtilisateur();
        ServiceComptable serviceComptable = new ServiceComptable();
        LocalDateTime now = LocalDateTime.now();
        Timestamp timestamp = Timestamp.valueOf(now);
        String datetime = timestamp.toString();
        Commande com = new Commande("itaosy",datetime,10000,1);
        List<Details>details = new ArrayList<>();
        try {
			details.add(new Details("BLK","L",2,"boss",1));
			details.add(new Details("WHT","XL",1,"nike",1 )); //deffaut fotsiny io fa avy eo vao ampidirina
		} catch (DetailsException e) {
			e.printStackTrace();
		}
        
      try {
    	 
			try {
				serviceComptable.ajouterCommande(com, details);
			} catch (ServiceStockException e) {
				e.printStackTrace();
			} catch (StockException e) {
				e.printStackTrace();
			}
			
	   } catch (ServiceComptableException | CommandeException | DetailsException e) {
			e.printStackTrace();
	   }
      List<User> users = userService.findUser("a");
      for(User u:users) {
    	  System.out.println(u.getNom());
      }
    }
}