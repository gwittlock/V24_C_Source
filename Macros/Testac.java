
import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;
import java.sql.*;
import java.sql.SQLException;
import java.sql.Statement;

imports System.Data;
imports System.Data.SqlClient;
imports System.Data.OleDb;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// MSaccess_archive.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
public class Testac implements WengMacro
{

	private final boolean DEBUG = false; // Set to "true" to test!

	public void main()
	{
		try
		{
			String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\TruMatic6000.mdb";
OleDbConnection connection;
String connetionString;
connetionString = ("Provider=Microsoft.Jet.OLEDB.4.0;Data Source=\'" + (accessFileName + "\';"));
connection = new OleDbConnection(connetionString);
connection.Open();

//	        Msg.Display("Begining conn");
//	        Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
//	        String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\TruMatic6000.mdb";
//	        String connURL = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb)};DBQ=" + accessFileName + ";PWD=";
//
//	        Msg.Display("Connecting");
//	        Connection con = DriverManager.getConnection(connURL, "", "");
//
//	        Msg.Display("Cretating Statement");
//	        Statement stmt = con.createStatement();

	        Msg.Display("Finished");
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	//        System.out.println("Conn done succesfully");
	//        stmt.executeUpdate("create table student ( Name string, ID integer )"); // create a student
	//        stmt.execute("insert into student values(‘Md. SHAHJALAL’, ‘02223540’)"); // insert data into student
	//        stmt.execute("select * from student"); // execute query in table student
	//        ResultSet rs = stmt.getResultSet(); // get any Resultt that came from our query
	//        if (rs != null) {
	//            while (rs.next()) {
	//                System.out.println("Name: " + rs.getString("Name") + " ID: " + rs.getString("ID"));
	//            }
	}

}



