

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

public class TestB implements WengMacro
{
	public void main()
	{
	 try
	 	{
		   String database="C:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\TruMatic6000.mdb";

		   //String url="jdbc:odbc:Driver={Microsoft Access Driver (*.mdb)}; DBQ=" + database + ";DriverID=22;READONLY=true";
		   String url = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb, *.accdb)};DBQ=" + database ;

		   Msg.Display("Set Class Forname");
		   Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
		   Msg.Display("Finished Set Class Forname");

		   Connection conn=DriverManager.getConnection(url);
		   Msg.Display("Finished Connecting to DB");

		   Statement st=conn.createStatement();
		   Msg.Display("Created Statement");

		   ResultSet rs=st.executeQuery("select * from Material");
		   Msg.Display("Set Resultset");

		   while(rs.next())
		   		{
		   			Msg.Display(rs.getString(1));
		   		}

		}

		catch(Exception ee)
			{System.out.println(ee);}

		}
}



//IE: ("create table student ( Name string, ID integer )"); // create a student
//IE: "( Name string, ID integer )"
 //   public void CreateTable(String sTableName, sNameValuePair )
//    {
//       	try
//    	{

//	        Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
//	        String accessFileName = "Centre";
//	        String connURL = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb, *.accdb);DBQ=" + sMDBPath;
//	        Connection con = DriverManager.getConnection(connURL, "", "");
//	        Statement stmt = con.createStatement();
//	       Msg.Display("Conn done succesfully");
	        //stmt.executeUpdate("create table " + sTableName +sNameValuePair); // create a student
//	        stmt.execute("insert into student values(‘Md. SHAHJALAL’, ‘02223540’)"); // insert data into student
//	        stmt.execute("select * from student"); // execute query in table student
//	        ResultSet rs = stmt.getResultSet(); // get any Resultt that came from our query
//	        if (rs != null) {
//	            while (rs.next()) {
//	               Msg.Display("Name: " + rs.getString("Name") + " ID: " + rs.getString("ID"));
//	            }
//	        }
//	        stmt.close();
//	        con.close();    	}

//    	}
//    	catch( Exception e )
//		{
//			ExceptionPrinter.StackTracePrint( e );
//		}
//
//    }