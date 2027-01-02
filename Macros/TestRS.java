
import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;
import java.sql.*;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
public class TestRS implements WengMacro
{
	private final boolean DEBUG = false;
	private final boolean TYPE = false;
	String DOUBLE_QUOTE = "\"";
	Statement stmt = null;

	ResultSet rs = null;
    /**
     * Creates a new instance of <code>blank</code>.
     */

    /**
     * @param args the command line arguments
     */
    public void main()
    {
        Statement stmt = null;

        ResultSet rs = null;

    	try
		{


			Initialize();

			//	OpenDB( MDB_Filename );
			String MDB_Filename = ("C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\TruMatic6000.mdb");

          	Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");

            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+MDB_Filename;

            Connection con = DriverManager.getConnection(connURL, "","");

			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "We are connected" + DOUBLE_QUOTE);

			dx = Model.DoubleGet("Length");
			dy = Model.DoubleGet("Width");

	    	int mysize = 10;

			String sql =  "SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";

			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "Select statement is < " + sql + " >" +DOUBLE_QUOTE);

			//Creating The Statement Object

            stmt = con.createStatement();
            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "RS Assigned" + DOUBLE_QUOTE);

			//Executing The Query

            rs = stmt.executeQuery(sql);
            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "createStatement Assigned" + DOUBLE_QUOTE);

            //getting ResultSetMetaData object

            ResultSetMetaData rsmd = rs.getMetaData();
            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "ResultSetMetaData Assigned" + DOUBLE_QUOTE);

			//getting number of columns in 'rs'

            int colCount = rsmd.getColumnCount();

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "Number Of Columns : " + colCount + DOUBLE_QUOTE);


//			Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
//
//			String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\cmdb.mdb";
//
//			String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;
//
//			Connection con = DriverManager.getConnection(connURL, "","");
	        // TODO code application logic here
        }
		catch(Exception e)
		{
			ExceptionPrinter.StackTracePrint(e);
		}
      finally
        {
            //Closing The DB Resources
            CloseDB();

            //Closing the ResultSet object

            try
            {
                if(rs!=null)
                {
                    rs.close();
                    rs=null;
                }
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }

            //Closing the Statement object
            try
            {
                if(stmt!=null)
                {
                    stmt.close();
                    stmt=null;
                }
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }

            //Closing the Connection object


        }

    }

	private void Initialize()
	{

		ClassVarsInit();
		if (DEBUG) Msg.Display("VarsInit");

		SymbolsInit();
		if (DEBUG) Msg.Display("SymbolsInit");

		if (DEBUG) Msg.Display("Finished initializing");

	}


	private ResultSet ReturnRS(String dbFile ,String query)
	 {
		ResultSet rs = null;

	  try
		  {

			try
			{

	            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");

	            String accessFileName = dbFile;

	            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;

	            Connection con = DriverManager.getConnection(connURL, "","");

	            Statement stmt = con.createStatement();

		      	//Executing the query
		      	rs = stmt.executeQuery(query);

		      	//conn.close();

			}
            catch(	ClassNotFoundException e)

            {

            	Msg.Display("Class Not Found");
			}
			//SetRsResults(rs);

	      //Moving the cursor from default position to 1st row.
	     // rs.next();
	      //Current record details.

		 }
 	catch (SQLException e)
       	{
			Msg.Display("Hello");
   			e.printStackTrace();

  		}

  		return rs;
 }

	private void UpdateTableVal(String sEXPath, String sMDBPath, String sTableName, String sFieldName, String sFieldValue, String sWhereName, String sWhereValue  )
	{


        try
        {
        		String[] CMD_ARRAY = { sEXPath, sMDBPath, sTableName, sFieldName, sFieldValue, sWhereName, sWhereValue };

        		for (String s : CMD_ARRAY);
//				Msg.Display(s);

				Process p = Runtime.getRuntime().exec(CMD_ARRAY);

				p.waitFor();

        }
    	catch (Exception ex)
    	{
       	 System.out.println("Oops! an error has occurred.");
        }


	}

	private void QueryDestroy()
	{
		AccessQuery.Destroy( query );
	}


	public static Connection getConnection (String db_url){
	    Connection conn = null;
	    try{
	        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	        conn = DriverManager.getConnection(db_url);
	    }catch(Exception e){
	        e.printStackTrace();
	    }
	    return conn;
	}

	public static void ConnectDB(String dbName)
	{

        try {

            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");

            String accessFileName = dbName;

            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;

            Connection con = DriverManager.getConnection(connURL, "","");

            Msg.Display("A1");

            Statement stmt = con.createStatement();

            //stmt.execute("select * from student"); // execute query in table student

            //ResultSet rs = stmt.getResultSet(); // get any Result that came from our query

            //if (rs != null)
             //while ( rs.next() ){

             //   System.out.println("Name: " + rs.getString("Name") + " ID: "+rs.getString("ID"));
             //   }

             //   stmt.close();
              //  con.close();
            }
            catch (Exception err) {
                System.out.println("ERROR: " + err);
            }
    }

  	public int getRows(ResultSet rs){
    	int totalRows = 0;

		try {

			Msg.Display("Getting the row count");
//            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
//
//            String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\cmdb.mdb";
//
//            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;
//
//            Connection con = DriverManager.getConnection(connURL, "","");
//
//            Statement stmt = con.createStatement();



        	rs.last();
        	totalRows = rs.getRow();

    		Msg.Display("The record count is < " + totalRows + " >");

        	rs.beforeFirst();

        //conn.close();
    }
    catch(Exception ex)  {
        return 0;
    }

    return totalRows ;
}

	public static void display(ArrayList<Object> arr)
    {
        for (int i = 0; i < arr.size(); i++) {
            Msg.Display(arr.get(i) + " ");
        }
    }

	private int ExecuteQuery( String mySql )
	{

		if (DEBUG) Msg.Display("The sql statement is " + mySql);

		query.Execute(mySql);

		int record_count;

		return query.Count();

	}

	private void OpenDB( String MDB_Filename)
	{
//				Msg.Display("we are here");
		tdbpath= MDB_Filename;
//		Msg.Display("tdbpath = " + tdbpath);

		dbIsOpen=db.Open(tdbpath);
//		Msg.Display("dbIsOpen = " + dbIsOpen);

		query = AccessQuery.Create( db );
//		Msg.Display("query = " + query);

	}


	private void CloseDB()
	{
		//conn.close();
		db.Close();
		AccessDb.Destroy( db );
		dbIsOpen=false;

	}
	private void ClassVarsInit()
	{
//		MDB_Filename = ("V:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\TruMatic6000.mdb");
//		OpenDB( MDB_Filename);
	}

	private void SymbolsInit()
	{
		//MDB_Filename = ("C:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\CMDB.mdb");

	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

	Vector<Integer> toolInfo = new Vector<Integer>();
	Vector<String> WZGinfo = new Vector<String>();
	Vector<String> Material = new Vector<String>();
	Vector<String> partName = new Vector<String>();// part name
	Vector<Integer> q = null;
	double dx;
	double dy;

	Connection connection = null;
	AccessDb	db = AccessDb.Create();
	AccessQuery	query = null;
	String tdbpath = null;
	//String MDB_Filename = null;
	File tdbFile = null;
	boolean dbIsOpen=false;
}
