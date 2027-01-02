
import Weng.System.*;
import Weng.Modeler.*;

import java.io.*;
import java.awt.*;
import javax.swing.JFileChooser;


public class ModelDump implements WengMacro
{
	private final boolean DEBUG = false;
	
	String REGPATH = Registry.REGROOT + "\\Preferences\\Debugging";
	private final String DEFPATH = "c:\\Program Files\\WE-CIM\\15.0";

	public void main()
	{
		try
		{
			String path = PathGet();
			if (path != null)
			{
				Model.Dump( path );
			}
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "ModelDmp failed." );
		}
	}
	
	private String PathGet()
	{
		String path = null;

		try
		{
			Frame frame;
			FileDialog dlg;
			String rootPath;

			rootPath = Registry.StringGet( REGPATH, "ModelDump" );
			if (rootPath == null || rootPath.length() < 1)
				rootPath = DEFPATH;
			
			frame = new Frame();
			dlg = new FileDialog( frame, "Select/Provide dump file path." );

			if (dlg != null)
			{
				dlg.setFile( "*.txt" );
				dlg.setDirectory( rootPath );
				dlg.setLocation( 250, 225 );
				dlg.show();
				
				if (dlg.getFile() != null)
				{
					path = dlg.getDirectory() + dlg.getFile();

					Registry.StringPut( REGPATH, "ModelDump", dlg.getDirectory() );
				}
			}
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

		return path;
	}
}
