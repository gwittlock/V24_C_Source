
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

public class ProcessBuilderCommandList implements WengMacro
 {

	public void main2(String[] args)
 	{
		// Execute the command line
		executeCommand(args);
	}

	public void executeCommand(String[] cmd)
	{
		if (cmd == null || cmd.length == 0)
		{
			System.out.println("Nothing to execute.");
			return;
		}
		try
		{
			// Iterate through String array in Java (args list)
			for (String s : cmd)
				System.out.println(s);
			Process process = Runtime.getRuntime().exec(cmd);

			try
			{
				process.waitFor();
			}
			catch (InterruptedException e)
			{
				e.printStackTrace();
			}
		}
		catch (IOException ioe)
		{
			ioe.printStackTrace();
		}
	}
}