
import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

import java.io.*;
import java.awt.*;
import javax.swing.JFileChooser;
import java.util.Vector;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// JavaConvertor.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
// Rewrites the selected java file after replacing all occurance of
// the substrings indicated in the method StringTableInit().
//
// A backup copy (*.bak) of the original file is also created.
//
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class JavaConvertor implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!
	
	private final String DEFPATH = "c:\\Program Files\\WE-CIM\\15.1";

	private StringPair [] m_stringTable = null;
	
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		// Inner class
		protected class StringPair
		{
			public StringPair( String pattern, String replacement )
			{
				m_pattern = pattern;
				m_replacement = replacement;
			}
			
			String m_pattern;
			String m_replacement;
		}
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	
	public void main()
	{
		if (DEBUG) Msg.Display( "JavaConvertor.java is running" );
		
		Msg.DiagnosticsEnable( DEBUG );
		
		try
		{
			Frame frame;
			FileDialog dlg;
			String path;
			
			StringTableInit();
			
			frame = new Frame();
			dlg = new FileDialog( frame, "Select the Java file to convert" );
			if (dlg != null)
			{
				dlg.setFile( "*.java" );
				dlg.setDirectory( DEFPATH );
				dlg.setLocation( 250, 225 );
				dlg.show();
				
				if (dlg.getFile() != null)
				{
					path = dlg.getDirectory() + dlg.getFile();
					
					FileConvert( path );

					Msg.Display( "Conversion of " + path + " is finished." );
				}
			}
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "Conversion failed." );
		}
		
		Msg.DiagnosticsEnable( false );
	}
	
	void FileConvert( String srcPath )
	{
		FileWriter writer;
		String [] buf;
		String bakPath;
		String path;
		
		path = FilePathGet( srcPath );
		if (path != null)
		{
			bakPath = path + ".bak";
			
			buf = FileRead( srcPath );
			
			if (buf != null)
			{
				FileWrite( bakPath, buf );
				Msg.Diagnostic( "Wrote <" + bakPath + ">" );
								
				Modify( buf );

				FileWrite( srcPath, buf );
				Msg.Diagnostic( "Wrote <" + srcPath + ">" );
			}
		}
	}
	
	private String [] FileRead( String srcPath )
	{
		String [] buf = null;
		
		try
		{
			BufferedReader reader;
			Vector vec;
			String string;

			vec = new Vector();
			reader = new BufferedReader( new FileReader( srcPath ) );
		
			while (true)
			{
				string = reader.readLine();
				if (string == null)
					break;  // at end-of-file
					
				vec.addElement(string);
			}
			
			reader.close();
			
			buf = new String[ vec.size() ];
			vec.copyInto( buf );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
		
		return buf;
	}
	
	private boolean FileWrite( String dstPath, String [] buf )
	{
		FileWriter writer;
		String string;
		int count, indx;
		boolean error = false;
		
		try
		{
			count = buf.length;
			writer = new FileWriter( dstPath );
			
			for (indx = 0;indx< count; ++indx)
			{
				string = buf[indx];
				writer.write( string );
				writer.write( "\r\n" );
			}
			
			writer.flush();
			writer.close();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
			error = true;
		}
		
		return error;
	}
		
	String FilePathGet( String fullyQualifiedPath )
	{
		String path = null;
		
		int indx= fullyQualifiedPath.lastIndexOf( '.' );
		if (indx > 0)
			path = fullyQualifiedPath.substring( 0,indx);

		return path;
	}
	
	private void Modify( String [] buf )
	{
		String string;
		int count, indx;
		
		count = buf.length;
		for (indx = 0;indx< count; ++indx)
		{
			Msg.Diagnostic( buf[indx] );
			string = SubstringsReplace( buf[indx] );
			if (string != null)
			{
				buf[indx] = string;
				Msg.Diagnostic( "===>" + buf[indx] );
			}
		}
	}
	
	private String SubstringsReplace( String string )
	{
		String newString;
		int count, indx;
		int jndxA, jndxB;
		boolean replacement = false;
		
		newString = string;
		
		count = m_stringTable.length;
		for (indx = 0;indx< count; ++indx)
		{
			jndxA = newString.indexOf( m_stringTable[indx].m_pattern );
			if (jndxA >= 0)
			{
				jndxB = jndxA + m_stringTable[indx].m_pattern.length();
				
				if (jndxA == 0)
				{
					newString =
						m_stringTable[indx].m_replacement
						+ newString.substring( jndxB, newString.length() );
				}
				else
				{
					newString =
						newString.substring( 0, jndxA )
						+ m_stringTable[indx].m_replacement
						+ newString.substring( jndxB, newString.length() );
				}
				
				replacement = true;
			}
		}
		
		return (replacement ? newString : null);
	}
	
	private void StringTableInit()
	{
		Vector vec = new Vector();
		
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		vec.add( new StringPair( "Bbi", "Weng" ) );
		vec.add( new StringPair( "\"Type ID\"", "\"Type_ID\"" ) );
		vec.add( new StringPair( "CNCFile.lastIndexOf", "CNCFile.lastIndexOf" ) );
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		
		m_stringTable = new StringPair[ vec.size() ];
		vec.copyInto( m_stringTable );
	}
}
