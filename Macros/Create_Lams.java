
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.CodeGen.MiscAddr;
import java.util.Vector;
import java.io.*;

public class Create_Lams implements WengMacro
{
	private boolean DEBUG = false;
	private boolean ACDB  = false;
	// We should chnage the path var to use var [ file | file | File | <the path> | Create DXF,1,false,&H8 ]
	/*//the &H8 parameter is the file type as defined in the app as follows...
		Global Const FILE_MM2 = &H1
		Global Const FILE_NST = &H2
		Global Const FILE_REM = &H4
		Global Const FILE_DXF = &H8
		Global Const FILE_DWG = &H10
		Global Const FILE_PSM = &H20
		Global Const FILE_PM4 = &H40
		Global Const FILE_CTG = &H80
		Global Const FILE_CNC = &H100
		Global Const FILE_PDB = &H200
		Global Const FILE_MDB = &H400
		Global Const FILE_ALL = &H800

		the true/false defines whether we show the preview pic or not

*/
	public void main()
	{
		try
		{
			Init();


			if (DEBUG) Msg.Display("passed Init()");

			LayersDump();

			if (DEBUG) Msg.Display("passed LayersDump()");

			ModelDump();

			Terminate();
		}
		catch (Exception e)
		{
			//Msg.Display("Failed to create <" + m_path + ">");
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	private void LayersDump() throws IOException
	{
  		DbTool	dbTool;
  		String	layers;
		int		count, indx;

		//layers = Model.StringGet("mac.layers").trim();
		layers = "On";
		if ( layers.equalsIgnoreCase("Off") )
			return;	// early exit

		StringDump( "  0" );
		StringDump( "SECTION" );

		StringDump( "  2" );
		StringDump( "TABLES" );

		StringDump( "  0" );
		StringDump( "TABLE" );

		StringDump( "  2" );
		StringDump( "LAYER" );

		if ( ACDB )
		{
			StringDump( "100" );
			StringDump( "AcDbSymbolTable" );
		}

		count = Model.EntityCount( Const.TOOL );
		for (indx = 0; indx < count; ++indx)
		{
			dbTool = Model.ToolGet( indx );

			if (dbTool.RefCount() > 0)
			{
				if ( ACDB )
				{
					StringDump( "100" );
					StringDump( "AcDbLayerTableRecord" );
				}

				StringDump( "  0" );
				StringDump( "LAYER" );

				StringDump( "  2" );
				StringDump( dbTool.Name() );

				StringDump( " 70" );
				StringDump( "  0" );

				StringDump( " 62" );
				StringDump( "  7" );

				StringDump( "  6" );
				StringDump( "CONTINUOUS" );
			}
  		}

		StringDump( "  0" );
		StringDump( "ENDTAB" );

		StringDump( "  0" );
		StringDump( "ENDSEC" );
	}

	private void ModelDump() throws IOException
	{
		StringDump( "  0" );
		StringDump( "SECTION" );

		StringDump( "  2" );
		StringDump( "ENTITIES" );

		LinesDump();

		if (DEBUG) Msg.Display("passed LinesDump()");

		ArcsDump();

		if (DEBUG) Msg.Display("passed ArcsDump()");

		HolesDump();

		if (DEBUG) Msg.Display("passed ArcsDump()");

		StringDump( "  0" );
		StringDump( "ENDSEC" );
	}

	private void LinesDump() throws IOException
	{
		DbLine	dbLine;
		int		count, indx;
		String sTmp;

		count = Model.EntityCount( Const.LINE );
		for (indx = 0; indx < count; ++indx)
		{
			dbLine = Model.LineGet( indx );

			 String str1 =  dbLine.Tool().Name();
			 String str2 = "Stock";

        	boolean isEqual1 = str1.equalsIgnoreCase(str2);


			 //Msg.Display("isEqual1 < " + isEqual1 + " >");
			if(isEqual1)
			{



			}
			else
			{
				LineDump( dbLine.Tool().Name(), dbLine.StartPt(), dbLine.EndPt() );
			}


		}
	}

	private void ArcsDump() throws IOException
	{
		DbArc		dbArc;
		Arc			geoArc;
		Point		ps;
		Point		pe;
		Point		pc;
		double		incang;
		double		ang0, ang1;
		double []	angles;
		int			count, indx;
		int			dir;
		boolean		circle;

		// fodder to initialize arc (minimize memory abuse)
		geoArc = new Arc( 0., 1., 0., 1., 0., 0., 0., 0., 0., -1 );
		angles = new double[2];

		count = Model.EntityCount( Const.ARC );
		for (indx = 0; indx < count; ++indx)
		{
			dbArc = Model.ArcGet( indx );

			ps = dbArc.StartPt();
			pe = dbArc.EndPt();
			pc = dbArc.CenterPt();

			geoArc.Assign( ps, pe, pc, dbArc.Dir() );

			incang = geoArc.IncludedAngle() * Const.RAD2DEG;
			circle = (Math.abs( incang - 360. ) < 1.e-2);

			StringDump( "  0" );
			StringDump( (circle ? "CIRCLE" : "ARC") );

			if ( ACDB )
			{
				StringDump( "100" );
				StringDump( (circle ? " AcDbCircle" : "AcDbArc") );
			}

			StringDump( "  8" );
			StringDump( dbArc.Tool().Name() );

			StringDump( " 10" );
			DoubleDump( pc.X() );

			StringDump( " 20" );
			DoubleDump( pc.Y() );

			StringDump( " 30" );
			DoubleDump( pc.Z() );

			StringDump( " 40" );
			DoubleDump( dbArc.Radius() );

  			if (circle == false)
  			{
				geoArc.Angles( angles );

				ang0 = angles[0] * Const.RAD2DEG;
				ang1 = angles[1] * Const.RAD2DEG;

				dir = geoArc.Dir();

				StringDump( " 50" );
				DoubleDump( ((dir > 0) ? ang0 : ang1) );

				StringDump( " 51" );
				DoubleDump( ((dir > 0) ? ang1 : ang0) );
			}
		}
	}

	private void HolesDump() throws IOException
	{
		DbHole	dbHole;
		DbTool	dbTool;
		Point	ps;
		Point	pe;
		Point	pc;
		double	radius;
		double	SIZE = 0.125;
		int		count, indx;
		int		toolType;
		boolean	isRound;

		ps = new Point();
		pe = new Point();

		count = Model.EntityCount( Const.HOLE );
		for (indx = 0; indx < count; ++indx)
		{
			dbHole = Model.HoleGet( indx );
			dbTool = dbHole.Tool();

			pc = dbHole.CenterPt();

			toolType = dbTool.IntGet("Type_ID");

			isRound = (toolType == Const.ROUND);
			radius = (isRound ? (0.5 * dbTool.DoubleGet("Diameter")) : SIZE );

			StringDump( "  0" );
			StringDump( "CIRCLE" );

			if ( ACDB )
			{
				StringDump( "100" );
				StringDump( " AcDbCircle" );
			}

			StringDump( "  8" );
			StringDump( dbHole.Tool().Name() );

			StringDump( " 10" );
			DoubleDump( pc.X() );

			StringDump( " 20" );
			DoubleDump( pc.Y() );

			StringDump( " 30" );
			DoubleDump( pc.Z() );

			StringDump( " 40" );
			DoubleDump( radius );

			if (isRound == false)
			{
				ps.Assign( pc.X(), (pc.Y() - SIZE), pc.Z() );
				pe.Assign( pc.X(), (pc.Y() + SIZE), pc.Z() );
				LineDump( "BOGUS", ps, pe );

				ps.Assign( (pc.X() - SIZE), pc.Y(), pc.Z() );
				pe.Assign( (pc.X() + SIZE), pc.Y(), pc.Z() );
				LineDump( "BOGUS", ps, pe );
			}
		}
	}

	private void LineDump( String layerName, Point ps, Point pe ) throws IOException
	{
		StringDump( "  0" );
		StringDump( "LINE" );

		if ( ACDB )
		{
			StringDump( "100" );
			StringDump( "AcDbLine" );
		}

		StringDump( "  8" );
		StringDump( layerName );

		StringDump( " 10" );
		DoubleDump( ps.X() );

		StringDump( " 20" );
		DoubleDump( ps.Y() );

		StringDump( " 30" );
		DoubleDump( ps.Z() );

		StringDump( " 11" );
		DoubleDump( pe.X() );

		StringDump( " 21" );
		DoubleDump( pe.Y() );

		StringDump( " 31" );
		DoubleDump( pe.Z() );
	}

	private void StringDump( String sval ) throws IOException
	{
		m_file.write( sval );
		m_file.write( "\n" );
	}

	private void DoubleDump( double dval ) throws IOException
	{
		m_file.write( m_fmt.Uncond( dval ) );
		m_file.write( "\n" );
	}

	private void Init() throws IOException
	{
		String	sval;
		int		ival;

		m_path = Model.StringGet( "DXFFile" );

		//Msg.Display("the path is < " + m_path + " >");

		sval = "Off";
		//DEBUG = sval.equalsIgnoreCase("On");

		ival = 4;

		m_fmt = new MiscAddr( "", 5, 1, 4, 1, 1, ival, "0." ) ;

		m_file = new FileWriter( m_path );
	}

	private void Terminate() throws IOException
	{
  		StringDump( "  0" );
		StringDump( "EOF" );

		m_file.flush();
		m_file.close();
	}

	private FileWriter	m_file;
	private String		m_path;
	private MiscAddr	m_fmt;

}

