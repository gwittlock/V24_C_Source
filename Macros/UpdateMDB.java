
import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import java.sql.*;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// CadDriver.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
public class UpdateMDB implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!

	public void main()
	{
		try
		{
			if (DEBUG) Msg.Display( "CadDriver.java is running" );

			Msg.Display("<1>");

			JdbcOdbcTest.main2();

			Msg.Display("<2>");

		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}

}

 class JdbcOdbcTest
{
	public static void main2( )
	{
		Msg.Display("<3>");
    	try
    	{
    		ResultSet rs;
    		String sMachineName;

		   Class.forName( "sun.jdbc.odbc.JdbcOdbcDriver" );
		   Msg.Display("<4>");

		   Connection conn;
		   Msg.Display("<5>");

		   conn = DriverManager.getConnection("jdbc:odbc:JavaMDB"); ////// IMP entry
		   Msg.Display("<6>");

		   Statement st = conn.createStatement();
		   Msg.Display("<7>");

		   rs = st.executeQuery("Select [Machine Types].* From [Machine Types] Where ([Machine Types].ID = 4 )");
		   Msg.Display("<8>");

		   while(rs.next())
		   {
		   		sMachineName = rs.getString("Display");
		   	 	Msg.Display(sMachineName);
		   }
			Msg.Display("<9>");
			String sql = "UPDATE 'Machines Types' set Description = 'Just a Test' Where ID = '1'";
			Msg.Display(sql);

   			st.executeUpdate(sql);
   			Msg.Display("<10>");

   			st.executeQuery("CREATE TABLE company " + "(co_code varchar(5), co_name VARCHAR(25) )");
   			Msg.Display("<11>");



		   conn.close();
     	}

      	catch (Exception e)
	    {
	    	ExceptionPrinter.StackTracePrint(e);
	    }
	}
}