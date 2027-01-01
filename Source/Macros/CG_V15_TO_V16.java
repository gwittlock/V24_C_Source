
import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

import java.io.*;
import java.awt.*;
import javax.swing.JFileChooser;
import java.util.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// CG_V15_TO_V16.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
// Converts a code generator from V15.1 to V16.0 format.
//
// Requires a copy of the code generator to exist on DEFPATH.
//
// A backup copy (*.bak) of the original file is also created.
//
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class CG_V15_TO_V16 implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!
	
	private final String DEFPATH = "c:\\Program Files\\WE-CIM\\16.5";

	private String HEADER_COMMENT = null;
	private String CLAMP_INFO = null;
	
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
			
			Initialize();
			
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
		FileWriter	writer;
		Vector		buf;
		String		bakPath;
		String		path;
		
		path = FilePathGet( srcPath );
		if (path != null)
		{
			bakPath = path + ".bak";
			
			buf = FileRead( srcPath );
			
			if (buf != null)
			{
				FileWrite( bakPath, buf );
				Msg.Diagnostic( "Wrote <" + bakPath + ">" );
								
				Modify( buf );  // the conversion

				FileWrite( srcPath, buf );
				Msg.Diagnostic( "Wrote <" + srcPath + ">" );
			}
		}
	}
	
	private Vector FileRead( String srcPath )
	{
		Vector buf = new Vector();
		
		try
		{
			BufferedReader reader;
			String string;

			reader = new BufferedReader( new FileReader( srcPath ) );
		
			while (true)
			{
				string = reader.readLine();
				if (string == null)
					break;  // at end-of-file
					
				buf.addElement(string);
			}
			
			reader.close();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
		
		return buf;
	}
	
	private boolean FileWrite( String dstPath, Vector buf )
	{
		FileWriter	writer;
		String		string;
		int			count, indx;
		boolean		error = false;
		
		try
		{
			count = buf.size();
			writer = new FileWriter( dstPath );
			
			for (indx = 0;indx< count; ++indx)
			{
				string = (String) buf.elementAt(indx);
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
	
	private void Modify( Vector buf )
	{
		String	srcString;
		String	resString;
		int		count, indx;
		
		// Simple string substitutions.
		count = buf.size();
		for (indx = 0;indx < count; ++indx)
		{
			srcString = (String) buf.elementAt(indx);
			Msg.Diagnostic( srcString );
			
			resString = SubstringsReplace( srcString );
			if (resString != null)
			{
				buf.setElementAt( resString, indx );
				Msg.Diagnostic( "===>" + resString );
			}
		}
		
		ClampInfoReplace( buf );
		
		HeaderUpdate( buf );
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
	
	// ASSUMPTION: The ClampInfo() method is not commented out.
	private void ClampInfoReplace( Vector buf )
	{
		String	string;
		int		startIndx, endIndx;
		int		indxA, indxB;
		int		count, indx;
		int		parens;
		
		startIndx = -1;
		endIndx = -1;
		
		// Find "private void ClampInfo()"
		count = buf.size();
		for (indx = 0;indx < count; ++indx)
		{
			indxA = ((String) buf.elementAt(indx)).indexOf("ClampInfo");
			
			if (indxA > 0)
			{
				indxB = ((String) buf.elementAt(indx)).indexOf("private");
				
				if (indxB >= 0 && indxB < indxA)
				{
					startIndx = indx;
					break;
				}
			}
		}
		
		if (startIndx > 0)
		{
			// Find the terminal curly-bracket.
			parens = 0;
			
			for (indx = startIndx; indx < count; ++indx)
			{
				if (((String) buf.elementAt(indx)).indexOf('{') >= 0)
				{
					++parens;
				}
				else if (((String) buf.elementAt(indx)).indexOf('}') >= 0)
				{
					--parens;
					
					if (parens <= 0)
					{
						endIndx = indx;
						break;
					}
				}
			}
		}
		
		if (startIndx > 0 && endIndx > startIndx)
		{
			// Do the replacement.
			
			for (indx = startIndx; indx <= endIndx; ++indx)
			{
				buf.removeElementAt( startIndx );
			}
			
			buf.insertElementAt( CLAMP_INFO, startIndx );
		}
	}

	private void HeaderUpdate( Vector buf )
	{
		int	indxA, indxB;
		int	count, indx;
		
		// Find eg. "public class ATC661 implements WengMacro"
		count = buf.size();
		for (indx = 0;indx < count; ++indx)
		{
			indxA = ((String) buf.elementAt(indx)).indexOf("WengMacro");
			
			if (indxA > 0)
			{
				indxB = ((String) buf.elementAt(indx)).indexOf("public");
				
				if (indxB >= 0 && indxB < indxA)
				{
					buf.insertElementAt( HEADER_COMMENT, indx );
					break;
				}
			}
		}
	}
	
	private void Initialize()
	{
		Calendar calendar = Calendar.getInstance();
		Date date = calendar.getTime();
        int day   = calendar.get(java.util.Calendar.DATE);
		int month = calendar.get(java.util.Calendar.MONTH) + 1;
		int year  = calendar.get(java.util.Calendar.YEAR);
		
		Vector vec = new Vector();
		
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		vec.add( new StringPair( "Bbi", "Weng" ) );
		vec.add( new StringPair( "\"Type ID\"", "\"Type_ID\"" ) );
		vec.add( new StringPair( "CNCFile.lastIndexOf", "CNCFile.lastIndexOf" ) );
		vec.add( new StringPair( "m_clamps", "m_clamp" ) );
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		
		m_stringTable = new StringPair[ vec.size() ];
		vec.copyInto( m_stringTable );
		
		HEADER_COMMENT =
			"// " + month + "/" + day + "/" + year + " -- Updated by CG_V15_TO_V16";
			
		CLAMP_INFO =
			  "\tprivate void ClampInfo()\n"
			+ "\t{\n"
			+ "\t\tDbEntity	zone;\n"
			+ "\t\tString		attribName;\n"
			+ "\t\tdouble		lldx, lldy;\n"
			+ "\t\tdouble		trdx, trdy;\n"
			+ "\t\tdouble		xclamp, yclamp;\n"
			+ "\t\tdouble		width;\n"
			+ "\t\tint			count, indx;\n"
			+ "\n"
			+ "\t\tzone = clfile.Entity();\n"
			+ "\n"
			+ "\t\tcount = zone.IntGet(\"_clamp_num\");\n"
			+ "\t\tif (count < 1)\n"
			+ "\t\t\treturn;\n"
			+ "\n"
			+ "\t\tif (DEBUG) output.Dump(\"CLAMP INFO\");\n"
			+ "\n"
			+ "\t\twidth = Model.DoubleGet(\"Width\");\n"
			+ "\n"
			+ "\t\tlldx = zone.DoubleGet(\"_clamp_lldx\");\n"
			+ "\t\tlldy = zone.DoubleGet(\"_clamp_lldy\");\n"
			+ "\n"
			+ "\t\ttrdx = zone.DoubleGet(\"_clamp_trdx\");\n"
			+ "\t\ttrdy = zone.DoubleGet(\"_clamp_trdy\");\n"
			+ "\n"
			+ "\t\tfor (indx = 0; indx < count; ++indx)\n"
			+ "\t\t{\n"
			+ "\t\t\tm_clamp[indx] = new SafeZone();\n"
			+ "\n"
			+ "\t\t\tattribName = \"_clamp\" + (indx+1) + \"_x\";\n"
			+ "\t\t\txclamp = zone.DoubleGet( attribName );\n"
			+ "\n"
			+ "\t\t\tattribName = \"_clamp\" + (indx+1) + \"_y\";\n"
			+ "\t\t\tyclamp = zone.DoubleGet( attribName );\n"
			+ "\n"
			+ "\t\t\tm_clamp[indx].Set(\n"
			+ "\t\t\t\txclamp, yclamp,\n"
			+ "\t\t\t\t(xclamp + lldx),\n"
			+ "\t\t\t\t(yclamp + lldy - width),\n"
			+ "\t\t\t\t(xclamp + trdx),\n"
			+ "\t\t\t\t(yclamp + trdy - width) );\n"
			+ "\t\t}\n"
			+ "\t}\n";
	}
}
