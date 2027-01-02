/**
 * @(#)blank.java
 *
 *
 * @author
 * @version 1.00 2012/4/4
 */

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

public class ResultSetMetaDataExample implements WengMacro
{
	private final boolean DEBUG = false;
	private final boolean TYPE = false;
	String DOUBLE_QUOTE = "\"";
	Statement stmt = null;

    public void main()
    {
        Connection con = null;

        Statement stmt = null;

        ResultSet rs = null;

        try
        {
            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Database Credentials" + DOUBLE_QUOTE);
            String MDB_Filename = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\TruMatic6000.mdb";

            //String URL = "jdbc:oracle:thin:@localhost:1521:XE";

            //String URL = "jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+MDB_Filename;
            String URL = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb)}; DBQ=" + MDB_Filename + ";DriverID=22;READONLY=true";

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Creating The Connection Object" + DOUBLE_QUOTE);

            con = DriverManager.getConnection(URL);

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Creating The Statement Object" + DOUBLE_QUOTE);

            stmt = con.createStatement();

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Constructing The SQL Query" + DOUBLE_QUOTE);

            int mysize = 10;

            String sql =  "SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Executing The Query" + DOUBLE_QUOTE);

            rs = stmt.executeQuery(sql);

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "getting ResultSetMetaData object" + DOUBLE_QUOTE);

            ResultSetMetaData rsmd = rs.getMetaData();

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "getting number of columns in 'rs'" + DOUBLE_QUOTE);

            int colCount = rsmd.getColumnCount();

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Number Of Columns : "+colCount  + DOUBLE_QUOTE);


        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        finally
        {
            //Closing The DB Resources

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

            try
            {
                if(con!=null)
                {
                    con.close();
                    con=null;
                }
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
        }
    }
}

