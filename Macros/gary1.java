
import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class gary1 implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!
	String DOUBLE_QUOTE = "\"";
	String sEXPath = DOUBLE_QUOTE + "C:\\_Dev\\UpdateTable\\UpdateTable\\bin\\Release\\UpdateTable.exe" + DOUBLE_QUOTE;
	String sMDBPath = DOUBLE_QUOTE + "C:\\Program Files (x86)\\WE-CIM\23.0\\Database\\gary.mdb" + DOUBLE_QUOTE;
    String sTableName = "Machines";
    String sFieldName = "Description";
    String sFieldValue = DOUBLE_QUOTE + "This is a test" + DOUBLE_QUOTE;
    String sWhereName = "ID";
    String sWhereValue =  "2";

	public void main()
	{
		try
		{
			if (DEBUG) Msg.Display( "UpdateMDB.java is running" );

			String[] CMD_ARRAY = { sEXPath, sMDBPath, sTableName, sFieldName, sFieldValue, sWhereName, sWhereValue };

			executeCommand(CMD_ARRAY);

			Msg.Display("<1>");

			//ProcessBuilderCommandList.main2();

			Msg.Display("<2>");

		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}

	private void executeCommand(String[] cmd)
	{
//		String sEXPath = "C:\\_Dev\\UpdateTable\\UpdateTable\\bin\\Release\\UpdateTable.exe";
//		String sMDBPath = "C:\\Program Files (x86)\\WE-CIM\23.0\\Database\\gary.mdb";
//        String sTableName = "Machines";
//        String sFieldName = "Description";
//        String sFieldValue = DOUBLE_QUOTE + "This is a test"; + DOUBLE_QUOTE;
//        String sWhereName = "ID";
//        String sWhereValue =  "1";


		if (cmd == null || cmd.length == 0)
		{
			System.out.println("Nothing to execute.");
			return;
		}
		try
		{
			// Iterate through String array in Java (args list)
			for (String s : cmd)
				Msg.Display(s);
				//String[] args = {ExePath, sMDBPath,sTableName, sFieldName, sFieldValue, sWhereName, sWhereValue};
				String[] CMD_ARRAY = { sEXPath, sMDBPath, sTableName, sFieldName, sFieldValue, sWhereName, sWhereValue };
				//Process process = Runtime.getRuntime().exec(cmd);
				Process process = Runtime.getRuntime().exec(CMD_ARRAY);


				process.waitFor();
		}
		catch (IOException ioe)
		{
			ioe.printStackTrace();
		}
	}


}


