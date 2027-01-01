//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// NOTE: Output from Msg.Display() statements will not be seen
// unless the application has activated the message display
// system via calls to MsgInit() (turned off by MsgTerm())
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

import Weng.System.*;

import java.io.File;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.EOFException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.util.Hashtable;
// import sun.tools.javac.Main;  -- depricated with 1.4

import java.lang.Object;
import java.net.URI;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import javax.tools.JavaFileObject;
import java.util.*;  // for collections

import Weng.System.ExceptionPrinter;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class WengVmEnv
{
	static private boolean DEBUG = false;
	
	static private boolean m_dos_shell = false;
	static private ErrSys m_errsys = null;
	static private String m_storagePath = new String();

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// NOTE: For some 'as yet unknown' reason, the following conditions
	// are true when main() is called via our instance of the JVM:
	// 1. args.length = 1
	// 2. args[0] = null
	//
	// Any attempt to do real processing when these conditions are true
	// causes an exception.
	//
	// When debugging this code via a DOS shell, we expect a single
	// command line argument in the form of either:
	// 1. ...\Test
	// 2. ...\Test.java
	//
	public static void main( String[] args )
	{
		m_dos_shell = true;

		if (args.length > 0 && args[0] != null)
		{
			int indx, jndx;

			// Assume a legitimate path with extension.
			String javaPath = args[0];

			indx = javaPath.lastIndexOf( ".java" );
			if (indx < 0)
			{
				javaPath += ".java";
				indx = javaPath.lastIndexOf( ".java" );
			}

			jndx = javaPath.lastIndexOf( '\\' );
			if (jndx >= 0)
			{
				String classPath = javaPath.substring( jndx+1, indx );

				StoragePathSet( ".\\" );

				// System.out.println( "compiling <" + javaPath + ">" );
				Msg.Debug( "compiling <" + javaPath + ">" );
				compile( ".;c:\\Weng\\V16\\AdvMach\\Debug\\dlls\\Weng.zip;c:\\jdk1.3.1\\lib\\tools.jar;c:\\jdk1.3.1\\jre\\lib\\rt.jar", javaPath );

				// System.out.println( "executing <" + classPath + ">" );
				Msg.Debug( "executing <" + classPath + ">" );
				execute( classPath );

				// System.out.println( "DONE" );
				Msg.Debug( "DONE" );
			}
			else
			{
				// System.out.println( "Bad command line argument" );
				Msg.Debug( "Bad command line argument" );
			}
		}
		else if (args.length < 1)
		{
			// System.out.println( "Missing command line argument" );
			Msg.Debug( "Missing command line argument" );
		}

		m_dos_shell = false;
	}

	public static void StoragePathSet( String storagePath )
	{
		m_storagePath = storagePath;
	}

	public static int compile( String classPath, String javaFile )
	{
		/////////////////////////////////////////////////////////
		// We're expecting a command line like:
		//    -classpath theclasspath -d thedestdir thejavafile"
		//
		// TODO: Note: It seems that the size of argArray is
		// critical to successful execution of compiler.compile().
		// If some of the elements of the array are empty or
		// uninitialized, compiler.compile() will fail, and the
		// VM will get hosed 'big time'.
		//

		// String cmdLine = "-verbose -classpath "+classPath+" -d "+m_storagePath+" "+javaFile;
		// String cmdLine = "-classpath " + classPath + " -d " + m_storagePath + " " + javaFile;
		//
		// String[] args = new String[6];
		// args[0] = "-verbose";
		//
		String[] args = new String[5];

		args[0] = "-classpath";
		args[1] = classPath;
		args[2] = "-d";
		args[3] = m_storagePath;
		args[4] = javaFile;

		boolean status = false;

		try
		{
			if (false)
			{
				/*
				Main compiler = null;
				
				if ( m_dos_shell )
				{
					compiler = new Main( System.out, "Compiler" );
				}
				else
				{
					Msg.Debug( "m_errsys <" + m_errsys + ">" );
					if (m_errsys == null)
						m_errsys = new ErrSys();
	
					Msg.Debug( "m_errsys <" + m_errsys + ">" );
					compiler = new Main( m_errsys, "Compiler" );
				}
	
				Msg.Debug( "compiler <" + compiler + ">" );
				if (compiler == null)
					return -1;
	
				Msg.Debug( "About to compile()" );
				status = compiler.compile( args );
	
				compiler = null;
				*/
			}
			else
			{
				// OutputStream outStream = ...;
				// OutputStream errStream = ...;
				Msg.Debug( "m_errsys <" + m_errsys + ">" );
				if (m_errsys == null)
					m_errsys = new ErrSys();

				JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
				// int result = compiler.run( null, null, m_errsys, "-sourcepath", "src", "Test.java" );
				int result = compiler.run( null, null, m_errsys, args );
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

		return ((status) ? 0 : -1);
	}

	public static int execute( String className )
	{
		SimpleLoader loader = new SimpleLoader( m_storagePath );

		try
		{
			Class temp = loader.loadClass( className );
			if (temp != null)
			{
				String name = null;
				
				Class [] classes = temp.getInterfaces();

				// 2006.12.10 (PE) -- I guess I don't quite understand
				// how isInterface() works, so I rolled my own ....
				//    if ( temp.isInterface() )
				//
				if ( ImplementsInterface( classes ) )
				{
					// NOTE: This branch would be unnecessary if
					// we were to change the class definition of
					// WengMacro from "public interface WengMacro"
					// to "public abstract class WengMacro"
					//					
					// Doing that would, however, require us to
					// update all of our (and our clients) macros
					// to declare a class as "public foo extends WengMacro"
					// instead of "public foo implements WengMacro".
					
					// Class [] classes = temp.getInterfaces();
					name = classes[0].getName();
					
					if (DEBUG) debug_name( "c:\\_tmp\\foo0.txt", name );
				}
				else
				{
					// NOTE: Class WengApp was introduced to 1) simplify
					// implementation of JFrame-type macros and 2) to
					// prevent the standard EWM message from appearing
					// when you try to run a JFrame-type macro without
					// declaring it as "implements WengMacro".
					
					Class super_class = temp.getSuperclass();
					if (super_class != null)
						name = super_class.getName();
					
					if (DEBUG) debug_name( "c:\\_tmp\\foo1.txt", name );
				}

				if (name != null)
				{
					if ( name.equals("Weng.System.WengMacro") )
					{
						WengMacro macro = (WengMacro) temp.newInstance();
						macro.main();
						macro = null;
					}
					else if ( name.equals("Weng.System.WengFrame") )
					{
						WengFrame app = (WengFrame) temp.newInstance();
						app.main();
						app = null;
					}
				}
			}
		}
		catch (Exception ex)
		{
			if (m_dos_shell == false && m_errsys == null)
				m_errsys = new ErrSys();

			// System.out.println( "Loader.execute() caught exception: " + ex );
			Msg.Debug( "Loader.execute() caught exception: " + ex );
			return -1;
		}

		loader = null;

		return 0;
	}

	private static boolean ImplementsInterface( Class [] classes )
	{
		return ((classes != null) && (classes.length > 0));
	}
	
	private static void debug_name( String path, String text )
	{
		try
		{
			BufferedWriter out = new BufferedWriter( new FileWriter(path) );
			out.write("name <" + text + ">\n" );
			out.close();
		}
		catch (IOException e)
		{
		}
	}

	
}

