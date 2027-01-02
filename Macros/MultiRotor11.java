/*
var [ fodder | nop | Create Rotors | 0 ]
var [ lam_name | str | Lam. Prefix |LAM_]
var [ od_diff | dbl | OD Difference | 0.003]
var [ id_diff | dbl | ID Difference | 0]
var [ id_ang | dbl | ID Angle | 0.0577777]
var [ cnt  | int | Slot Count | 28 ]
var [ lam_cnt  | int | Lam. Count | 225 ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.MiscAddr;
import java.io.*;
import java.util.*;
import Weng.CodeGen.MiscAddr;
import java.util.Vector;
import java.io.*;

// Created for Advanced Rotors

// 02/04/2017 -- Initial Implementation GCW

public class MultiRotor11 implements WengMacro
{
	private boolean DEBUG = true;
	private boolean ACDB  = false;
	private double xc = 0;
	private double yc = 0;
	private int SlotCnt = VarSys.IntGet( "cnt");
	private int LamCnt = VarSys.IntGet( "lam_cnt");
	private double NewODRadius = VarSys.DblGet( "od_diff");
	private double PI = 3.14159265358979;
	private double halfarc = 180;
	private DbEntity  dbFirstTrimEnt, dbLastTrimEnt, dbIDEnt, dbMyProfEnt;
	private String lam_name = VarSys.StrGet( "lam_name");
	private String srcpath;
	private double orient = VarSys.DblGet( "id_ang");
	private double neworient, idorient;
	private int lamindx = 1;
	private Point cmdPT;
	String lamCmd;
	private DbTool		m_cmd;
	private double cmdYc;
	private DbProfile nMyProfID;
	private DbTool		dbToolNum1;
	private int ID_Layer_ID, KEYWAY_Layer_ID;
	private double RadHolder = 0 ;
	private double RadHolder2 = 0 ;
	//String REGPATH = Registry.REGROOT + "\\ConfigurationManager";
	//String CMDBPath = Registry.StringGet( REGPATH, "DataBase" );

	String MM2File = Registry.StringGet( Registry.REGROOT + "\\Fabrication\\FileOpen", "LastMM2");
	String sDXFPost = Registry.StringGet( Registry.REGROOT + "CodeGeneration", "JavaFile");

	public void main()
	{

		try
		{


			//Msg.Display( "The orient is:< " + orient + " >");

			for (lamindx = 0; lamindx < LamCnt; ++ lamindx)

			{
				//neworient = (orient * lamindx);
				neworient = neworient + orient;

				idorient = idorient + orient;

				srcpath = FilePathGet(MM2File);

				String sMyFile = srcpath + lam_name + (lamindx+1) + ".dxf";

				FindODLayer();

				ChangeODRadius();

				lamCmd = lam_name + (lamindx + 1 );

				m_cmd = new DbTool("LAM_CMD");

				Model.ActiveToolSet( m_cmd );

				if ((lamindx % 2) == 0)
				{
					cmdYc = ( yc + 1 );
				}
				else
				{
					cmdYc = ( yc - 1 );
				}

				new DbCommand(cmdPT.X(), cmdYc, 0, lamCmd);

				Selector.Flush();


				FindSlotLayer();


//			Portal.Execute("*selector:filter: encoded=128");
//
//
//				Selector.Flush();
//
//				Selector.Flush();
//
//				Viewer.RefreshView();
//
//				Portal.Execute("selector:filter: encoded=128");
//				Portal.Execute("selector:select:id=58");
//				Portal.Execute("selector:filter: encoded=32");
//				Portal.Execute("selector:filter: encoded=32");
//				Portal.Execute("selector:select:id=8");
//


				FindKeyWay();

				FindIDLayer();

				//ChangeIDRadius();

				//Selector.Flush();

				//FindKeyWay();

				//dbToolNum1 = Model.ToolByStation(2);

				//Portal.Execute("*selector:selectallrefsto:id=" + dbToolNum1.Id());
				dbToolNum1 = Model.ToolByStation(1);
				Portal.Execute("*selector:selectallrefsto:id=" + dbToolNum1.Id());
//
				Portal.Execute(")*selector:filter: encoded=1016");
//				Portal.Execute("*selector:selectallrefsto:id=7");
//
//				dbToolNum1 = Model.ToolByStation(1);
//				Portal.Execute("*selector:selectallrefsto:id=" + dbToolNum1.Id());

				//Editor.Rotate( xc, yc, neworient, 0 );
//
//				Portal.Execute(")*selector:filter: encoded=1016");
//
//
//				Msg.Display("The keywayid is < " + KEYWAY_Layer_ID + " >");

//				Selector.Flush();
//
				Selector.Flush();

				Portal.Execute("*selector:filter: encoded=1016");

				Portal.Execute("*selector:selectall:");

				int wzId = Model.FeatureGet("_repo_zone_1").Id();

				Portal.Execute("Feature:Modify:id=" + wzId + ",selected=1");

				Viewer.RefreshView();


				String dstFileName = srcpath + lam_name + (lamindx+1) + ".mm2";

			//	Msg.Display(dstFileName);

				DeleteODLayer();

				Selector.All( true );
				Selector.Restrictions( false );
				Selector.AddAll();

				Portal.Execute("file:exportmm2: file=\"" + dstFileName + "\"");

				//CodeTheFile(sMyFile);

				SaveTheFile(sMyFile);

				ModelDump();

				Terminate();


				Model.ImportMM2(MM2File);
				Viewer.RefreshView();

			}

			Msg.Display( "Finished." );

		}

		catch( Exception e )

		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "Macro failed." );
		}
	}


	private void FindODLayer()
	{
		int			count, indx;
		int 		lLayerID;

		count = Model.EntityCount(Const.TOOL);
		for (indx = 0; indx < count; ++indx)
		{
			DbTool dblayer = Model.ToolGet(indx);
			Portal.Execute("*selector:filter: encoded=1016");

			if (dblayer.Name().equalsIgnoreCase("OD"))
			{
				Portal.Execute("*selector:selectallrefsto:id=" + dblayer.Id());

				Model.ActiveToolSet( dblayer );
				continue;
			}
		}
	}

	private void DeleteODLayer()
	{
		int			count, indx;
		int 		lLayerID;

		count = Model.EntityCount(Const.TOOL);

		Selector.Flush();

		for (indx = 0; indx < count; ++indx)
		{
			DbTool dblayer = Model.ToolGet(indx);
			Portal.Execute("*selector:filter: encoded=1016");

			if (dblayer.Name().equalsIgnoreCase("OD"))
			{
				Portal.Execute("*selector:selectallrefsto:id=" + dblayer.Id());

				Portal.Execute("create:delete:selected=1");

				continue;
			}
		}
	}

	private void FindIDLayer()
	{
		int			count, indx, count2, indx2, type;
		int 		lLayerID;
		String		cmd;
		DbCommand	dbCommand;
		int			id, selcount;
		DbFeature	dbFeature = null;

		DbEntity dbEntity = null;

		Selector.Flush();

		count = Model.EntityCount(Const.TOOL);

			Portal.Execute("*selector:filter: encoded=1016");

		//Msg.Display("The EntityCount count is < " + count + " > ");


		for (indx = 0; indx < count; ++indx)
		{
			DbTool dblayer = Model.ToolGet(indx);
			//Portal.Execute("*selector:filter: encoded=128");

			if (dblayer.Name().equalsIgnoreCase("INSIDE"))
			{

				//Portal.Execute("*selector:selectallrefsto:id=" + dblayer.Id());
				Portal.Execute("selector:selectallrefsto:id=" + dblayer.Id());

				selcount = Selector.Count();

				//Msg.Display("The idorient  is < " + idorient + " > ");
				Editor.Rotate( xc, yc, idorient, 0 );

				//Msg.Display("neworient is < " + idorient + " >");

				ID_Layer_ID = dblayer.Id();

			//	if (DEBUG) Msg.Display("JJJ < " + ID_Layer_ID);
				count2 = Selector.Count();

				for (indx2 = 0; indx2 < count2; ++indx2)
				{
					dbEntity = Selector.Get( indx2 );

					type = dbEntity.Type();

					if(type == Const.PROFILE)
					{



						dbToolNum1 = Model.ToolByStation(2);

						Model.ActiveToolSet( dbToolNum1 );

						cmd = "create:offsetprofile: toolid="
							+ dbToolNum1.Id()
							+ ",profid="
							+ dbEntity.Id()
							+ ",partprof=0,zlevel=0,dir =1,dist = 0,explode = 0,sharp =60";

						if ( Portal.Execute( cmd ) )
							{
								id = Portal.IntGet("id");
								dbFeature = new DbFeature();
								dbFeature.Id( id );
							}

							dbEntity.Delete();
					}

				}

				continue;
			}
		}
	}


	private void FindSlotLayer()
	{
		int			count, indx, count2, indx2, type;
		int 		lLayerID;
		double		CirAng = 360;
		double orient = CirAng/SlotCnt;
		String		cmd;
		int			id;
		NewODRadius = VarSys.DblGet( "od_diff");



		DbFeature	dbFeature = null;

		DbEntity dbEntity = null;

		count = Model.EntityCount(Const.TOOL);


		for (indx = 0; indx < count; ++indx)
		{
			DbTool dblayer = Model.ToolGet(indx);

			Portal.Execute("*selector:filter: encoded=128");


			if (dblayer.Name().equalsIgnoreCase("SLOT"))
			{
				Portal.Execute("*selector:selectallrefsto:id=" + dblayer.Id());

				count2 = Selector.Count();



				for (indx2 = 0; indx2 < count2; ++indx2)
				{
					dbEntity = Selector.Get( indx2 );

					type = dbEntity.Type();

					if(type == Const.PROFILE)
					{
						RadHolder2 = RadHolder2 + NewODRadius;

						//Msg.Display("Rad Holder is " + RadHolder2 + " and the new radius is " +  NewODRadius);

						Portal.Execute("Transform:Move: sx=0.0,sy=0.0,sz=0.0,ex=0.0,ey=" + (RadHolder2 * -1) + ",ez=0.0,copies=0");

//						dbToolNum1 = Model.ToolByStation(3);
//
//						Model.ActiveToolSet( dbToolNum1 );
//
//						cmd = "create:offsetprofile: toolid="
//							+ dbToolNum1.Id()
//							+ ",profid="
//							+ dbEntity.Id()
//							+ ",partprof=0,zlevel=0,dir =1,dist = 0,explode = 0,sharp =60";
//
//						if ( Portal.Execute( cmd ) )
//							{
//								id = Portal.IntGet("id");
//								dbFeature = new DbFeature();
//								dbFeature.Id( id );
//							}
//
//						if (DEBUG) Msg.Diagnostic( "SLOT PROF ID IS:" + dbFeature.Id() );
//
//						Selector.Flush();
//						Selector.All( false );
//						Selector.Line( false);
//						Selector.Arc( false);
//						Selector.Feature( true);
//
//						Selector.AddAllRefsTo(dbToolNum1);
//
//						indx = count;
//
//						indx2 = count2;
//
//						dbEntity.Delete();
//
						Editor.Rotate( xc, yc, orient, (SlotCnt-1) );
					continue;

					}
				}

				continue;
			}
		}

	}

	private void FindKeyWay()
	{
		int			count, indx, lLayerID, selcount;
		DbEntity	dbStEnt, dbEndEnt;
		DbCurve		dbTrimCurve1, dbTrimCurve2, dbTrimArc;

		Selector.Flush();

		count = Model.EntityCount(Const.TOOL);


		for (indx = 0; indx < count; ++indx)
		{
			DbTool dblayer = Model.ToolGet(indx);
			Portal.Execute("*selector:filter: encoded=128");

			if (dblayer.Name().equalsIgnoreCase("KEYWAY"))
			{

				KEYWAY_Layer_ID = dblayer.Id();
				Portal.Execute("*selector:selectallrefsto:id=" + dblayer.Id());
//Msg.Display("l bla" + KEYWAY_Layer_ID );
				selcount = Selector.Count();

				//Msg.Display("The keyway count is < " + selcount + " > ");

			//	Msg.Display("neworient is < " + neworient + " >");
				Editor.Rotate( xc, yc, neworient, 0 );
//
//				dbStEnt = Selector.Get(1);
//				dbFirstTrimEnt = Selector.Get(2);
//
//				dbEndEnt= Selector.Get(selcount-1);
//				dbLastTrimEnt = Selector.Get(selcount -2);
//
//				dbStEnt.Delete();
//				dbEndEnt.Delete();
//
//				dbTrimCurve1 = DbCurve.DbCurve( dbStEnt);
//				dbTrimCurve2 = DbCurve.DbCurve( dbEndEnt);
//				dbTrimArc = DbCurve.DbCurve( dbIDEnt);

				continue;
			}
		}
	}

	private void ChangeODRadius()
	{

		DbArc dbArc = null;
		DbCurve dbCurve = null;
		DbEntity dbEntity = null;
		DbArc			geoArc;
		NewODRadius = VarSys.DblGet( "od_diff");

		//Msg.Display( "NewODRadius Before calculation is. < " + NewODRadius + " > and the lam indx is " + lamindx);

		Point cp = null;
		Point sp = null;
		Point ep = null;
		Point mp = null;
		double		incang;
		int			count, indx, type, deleteID;
		boolean		circle;
		double angles[] = new double[2];

		double		ang0, ang1;
		int			dir;
		String lamCmd;

		dbToolNum1 = Model.ToolByStation(1);

		Model.ActiveToolSet( dbToolNum1 );

		Portal.Execute("*selector:selectallrefsto:id=" + dbToolNum1);


		count = Selector.Count();

		if (DEBUG) Msg.Diagnostic( "count:" + count );

		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get( indx );
			deleteID = dbEntity.Id();
			dbCurve = DbCurve.DbCurve( dbEntity);
			type = dbEntity.Type();

			if( type == Const.ARC)
			{

				dbArc = DbArc.DbArc( dbEntity );

				cp = dbArc.CenterPt();
				ep = dbArc.EndPt();
				sp = dbArc.StartPt();
				mp = dbArc.MidPt();
				dir = dbArc.Dir();
				xc = cp.X();
				yc = cp.Y();

				cmdPT = cp;

				RadHolder = RadHolder + NewODRadius;

			//Msg.Display( "What is the delete id. < " + deleteID + " >");

				DbCurve Rgtoff = dbArc.Offset(RadHolder, Const.LEFT);

				Selector.Flush();
				Portal.Execute("selector:filter: encoded=32");
				Portal.Execute("selector:select:id=" + deleteID);
				//Portal.Execute("create:delete:selected=1");

				//dbCurve.Delete();

			}

		}

	}

	private void ChangeIDRadius()
	{

		DbArc dbArc = null;
		DbCurve dbCurve = null;
		DbEntity dbEntity = null;
		DbEntity dbDeleteEntity = null;
		DbArc			geoArc;

		Point cp = null;
		Point sp = null;
		Point ep = null;
		Point mp = null;
		double		incang;
		double temprad = -1;
		int			count, indx, type;
		boolean		circle;
		double angles[] = new double[2];

		double		ang0, ang1;
		int			dir;



		count = Selector.Count();

		if (DEBUG) Msg.Display( "id select count:" + count );

		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get( indx );

			type = dbEntity.Type();

			if(type == Const.PROFILE)
			{

				dbDeleteEntity = dbEntity;

				dbToolNum1 = Model.ToolByStation(2);

				Model.ActiveToolSet( dbToolNum1 );

				dbCurve =DbCurve.DbCurve(dbEntity);

				Portal.Execute("create:offsetprofile: toolid=" + dbToolNum1.Id() + ",profid=" + dbEntity.Id() + ",partprof=0,zlevel=0,dir =1,dist = 0,explode = 0,sharp =60");

				if (DEBUG) Msg.Display( "we should delete id:" + dbDeleteEntity.Id() );
			}

			if( type == Const.ARC)
			{
				dbArc = DbArc.DbArc( dbEntity );
				if(dbArc.Radius() > temprad)
				{
				}
				dbIDEnt = dbEntity;

				cp = dbArc.CenterPt();
				ep = dbArc.EndPt();
				sp = dbArc.StartPt();
				mp = dbArc.MidPt();
				dir = dbArc.Dir();
				xc = cp.X();
				yc = cp.Y();

				//dbCurve = dbArc.Offset(NewODRadius, Const.LEFT);
			}

		}
			dbDeleteEntity.Delete();
	}

	String FilePathGet( String fullyQualifiedPath )
	{
		String path = null;

		int indx= fullyQualifiedPath.lastIndexOf( '\\' );
		if (indx > 0)
			path = fullyQualifiedPath.substring( 0,indx);

			path = path + "\\";

		return path;
	}



		private void CodeTheFile(String dstFileName)
	{
		String CgFile = sDXFPost;
		String	cmd;

		Portal.Execute("*attrib:headset: name= $cgfile,val=" + CgFile);
		//Model.StringSet("cgfile","C:\\1wittlockeng\\Customers\\Advanced Rotor\\PolePiece\\DXFpost.java\"");

		//cmd = "*attrib:headset:name=\"$" attrib_name) & ",val=" & QStr(Value)

		//HeaderStringSet("cgfile", sCGFile)

		//Portal.Execute("file:exportmm2: file=\"" + dstFileName + "\"");

		String sMyFile = "\"" + srcpath + lam_name + (lamindx+1) + ".dxf\"";

		Msg.Display(sMyFile);

		cmd="Admin:GlobalModel:";
		Portal.Execute(cmd);

		cmd="codegen:generate:cgfile=" + CgFile + ",ncfile=" + sMyFile + ",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=0,Sticky=1,BiDir=1,Seq_Opt=2,AllHolesFirst=1,HolesByToolOrder=1,ByCompletePart=1,HolesAcrossLocalNest=0";
		Portal.Execute(cmd);

		Msg.Display(cmd);
		cmd="Admin:GlobalModel:";
		Portal.Execute(cmd);


		//"Admin:VarSys:StrPut: name="file",val="C:\1wittlockeng\Customers\Advanced Rotor\Special_Lams\speciallams.dxf""
		//cmd = "Admin:VarSys:StrPut: name=\"file\",val=\"" + sMyFile +"\"";

		//Portal.Execute(cmd);

	}


	private void SaveTheFile(String dstFileName) throws IOException
	{
		//Portal.Execute("file:exportmm2: file=\"" + dstFileName + "\"");
				String	sval;
		int		ival;

		m_path = dstFileName;

		sval = "Off";
		DEBUG = sval.equalsIgnoreCase("On");

		ival = 4;

		m_fmt = new MiscAddr( "",5, 1, 6, 1, 0, 6, "0.0" );

		m_file = new FileWriter( m_path );
	}

		private void Terminate() throws IOException
	{
  		StringDump( "  0" );
		StringDump( "EOF" );

		m_file.flush();
		m_file.close();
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

		count = Model.EntityCount( Const.LINE );
		for (indx = 0; indx < count; ++indx)
		{
			dbLine = Model.LineGet( indx );

			if (dbLine.Tool().Name().equalsIgnoreCase("Stock"))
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
			StringDump( "0" );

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
			StringDump( "0" );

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

		if( contains( layerName, "stock" ) == false )
		{



			if ( ACDB )
			{
				StringDump( "100" );
				StringDump( "AcDbLine" );
			}

			StringDump( "  8" );
			StringDump( "0" );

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
	}

	private void StringDump( String sval ) throws IOException
	{
		m_file.write( sval );
		m_file.write( "\n" );
	}

	private void DoubleDump( double dval ) throws IOException
	{
		m_file.write( "    " + m_fmt.Uncond( dval ) );
		m_file.write( "\n" );
	}
	public boolean contains( String haystack, String needle )
	{
  		haystack = haystack == null ? "" : haystack;
  		needle = needle == null ? "" : needle;


  		return haystack.toLowerCase().contains( needle.toLowerCase() );
	}

	private FileWriter	m_file;
	private String		m_path;
	private MiscAddr	m_fmt;

}
