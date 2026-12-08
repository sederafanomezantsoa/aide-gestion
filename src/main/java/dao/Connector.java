package dao;
import java.sql.*;

public class Connector {
	public static final String server = "jdbc:mysql://localhost:3306/gestion";
	public static final String user ="sedera";
	public static final String pw ="TJ @sedera";
	
	private Connector() {} //tsy ho instantiena
	
	public static Connection getConnection() throws SQLException,ClassNotFoundException{
		Class.forName("com.mysql.cj.jdbc.Driver");
		return DriverManager.getConnection(server,user,pw);
	}
}