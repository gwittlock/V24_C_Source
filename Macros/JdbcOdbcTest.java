
import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.sql.*;

public class JdbcOdbcTest implements WengMacro
{
	public  void main( String args[] )
	{
	    try
	   {
		   Class.forName( "sun.jdbc.odbc.JdbcOdbcDriver" );
		   Connection conn;
		   conn = DriverManager.getConnection("jdbc:odbc:myJavaMDB"); ////// IMP entry
		   System.out.println("Successfully connected");

		   Statement st = conn.createStatement();

		   st.executeUpdate("CREATE TABLE company " + "(co_code varchar(5), co_name VARCHAR(25) )");
		   System.out.println("Table Created");
		   conn.close();
	   }

    	catch (Exception e)
	    {
	    	System.out.println("Could not execute query" +e);
	    }
   	}
}