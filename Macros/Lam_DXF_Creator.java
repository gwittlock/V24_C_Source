/*
var [ fodder | nop | Create Rotors | 0 ]
var [ lam_name | str | Lam. Prefix |LAM_]
var [ od_diff | dbl | OD Difference | 0.02]
var [ id_diff | dbl | ID Difference | 0]
var [ id_ang | dbl | ID Angle |5]
var [ cnt  | int | Slot Count | 85 ]
var [ lam_cnt  | int | Lam. Count | 5 ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.MiscAddr;
import java.io.*;
import java.util.*;


// Created for Advanced Rotors

// 02/04/2017 -- Initial Implementation GCW

public class Lam_DXF_Creator implements WengMacro
{
	private final boolean DEBUG = false;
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
	private double neworient;
	private int lamindx = 1;
	private Point cmdPT;
	String lamCmd, sMyFile;
	private DbTool		m_cmd;
	private double cmdYc;
	private DbProfile nMyProfID;
	private DbTool		dbToolNum1;

	//Make Sure too set the Computer\HKEY_CURRENT_USER\Software\WE-CIM\24.0\CadToCode\DXFPost to the full path
	//and filename of the dxfpost.java
	String REGPATH = Registry.REGROOT + "\\CadToCode";
	String DXFPostPath = Registry.StringGet( REGPATH, "DXFpost" );

	String MM2File = Registry.StringGet( Registry.REGROOT + "\\Fabrication\\FileOpen", "LastMM2");

	public void main()
	{

		try
		{

			//Msg.Display( "The orient is:< " + orient + " >");

			for (lamindx = 0; lamindx < LamCnt; ++ lamindx)

			{
				neworient = (orient * lamindx);

				srcpath = FilePathGet(MM2File);

				sMyFile = srcpath + lam_name + (lamindx+1) + ".dxf";

				FindODLayer();

				if (DEBUG) Msg.Display(" The ncfile name is: " + sMyFile);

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

				Selector.Flush();


				FindIDLayer();

				ChangeIDRadius();

				Selector.Flush();

				FindKeyWay();

				Selector.Flush();


				Selector.Flush();

				Portal.Execute(")*selector:filter: encoded=1016");

				Portal.Execute(")*selector:selectall:");

				int wzId = Model.FeatureGet("_repo_zone_1").Id();

				Portal.Execute("Feature:Modify:id=" + wzId + ",selected=1");

				Viewer.RefreshView();
//
				DoLeadIns();

				//SaveTheFile(sMyFile);
				DoCodeGen();

				//Model.ImportMM2(MM2File);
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

	private void FindIDLayer()
	{
		int			count, indx, count2, indx2, type;
		int 		lLayerID;
		String		cmd;
		DbCommand	dbCommand;
		int			id;
		DbFeature	dbFeature = null;

		DbEntity dbEntity = null;

		count = Model.EntityCount(Const.TOOL);
		for (indx = 0; indx < count; ++indx)
		{
			DbTool dblayer = Model.ToolGet(indx);
			Portal.Execute("*selector:filter: encoded=128");

			if (dblayer.Name().equalsIgnoreCase("ID"))
			{
				Portal.Execute("*selector:selectallrefsto:id=" + dblayer.Id());
				count2 = Selector.Count();

				for (indx2 = 0; indx2 < count2; ++indx2)
				{
					dbEntity = Selector.Get( indx2 );

					type = dbEntity.Type();

					if(type == Const.PROFILE)
					{

						Editor.Rotate( xc, yc, neworient, 0 );

						dbToolNum1 = Model.ToolByStation(1);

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

						Portal.Execute("Transform:Move: sx=0.0,sy=0.0,sz=0.0,ex=0.0,ey=" + (NewODRadius*-1) + ",ez=0.0,copies=0");

						dbToolNum1 = Model.ToolByStation(1);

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

						if (DEBUG) Msg.Diagnostic( "SLOT PROF ID IS:" + dbFeature.Id() );

						Selector.Flush();
						Selector.All( false );
						Selector.Line( false);
						Selector.Arc( false);
						Selector.Feature( true);

						Selector.AddAllRefsTo(dbToolNum1);

						indx = count;

						indx2 = count2;

						dbEntity.Delete();

						Editor.Rotate( xc, yc, orient, SlotCnt );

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

		count = Model.EntityCount(Const.TOOL);
		for (indx = 0; indx < count; ++indx)
		{
			DbTool dblayer = Model.ToolGet(indx);
			Portal.Execute("*selector:filter: encoded=128");

			if (dblayer.Name().equalsIgnoreCase("KEYWAY"))
			{
				Portal.Execute("*selector:selectallrefsto:id=" + dblayer.Id());

				selcount = Selector.Count();

				dbStEnt = Selector.Get(1);
				dbFirstTrimEnt = Selector.Get(2);

				dbEndEnt= Selector.Get(selcount-1);
				dbLastTrimEnt = Selector.Get(selcount -2);

				dbStEnt.Delete();
				dbEndEnt.Delete();

				dbTrimCurve1 = DbCurve.DbCurve( dbStEnt);
				dbTrimCurve2 = DbCurve.DbCurve( dbEndEnt);
				dbTrimArc = DbCurve.DbCurve( dbIDEnt);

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
		int			count, indx, type;
		boolean		circle;
		double angles[] = new double[2];

		double		ang0, ang1;
		int			dir;
		String lamCmd;

		dbToolNum1 = Model.ToolByStation(1);

		Model.ActiveToolSet( dbToolNum1 );


		count = Selector.Count();

		if (DEBUG) Msg.Diagnostic( "count:" + count );

		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get( indx );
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

				NewODRadius = (NewODRadius * lamindx);

				//Msg.Display( "NewODRadius is. < " + NewODRadius + " >");

				DbCurve Rgtoff = dbArc.Offset(NewODRadius, Const.RIGHT);

				dbArc.Delete();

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

				dbToolNum1 = Model.ToolByStation(1);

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

	private void DoLeadIns()
	{

	}

	private void SaveTheFile(String dstFileName)
	{
		Portal.Execute("file:exportmm2: file=\"" + dstFileName + "\"");
	}

		private void DoCodeGen()
	{

		cgfile = Model.StringGet("cgfile");
		String	cmd;




		Model.StringSet("ncfile",sMyFile);
		Model.StringSet("cg.comment1","");
		Model.StringSet("cg.units","Metric");
		Model.StringSet("cgfile", cgfile);
		Model.IntSet("OptAlgorithm",1);
		Model.IntSet("opttoolpath",1);
		Model.IntSet("Sticky",10);
		Model.IntSet("subs",0);

		if(DEBUG) Msg.Display ("Code Gen is: " + DXFPostPath + " and the output is:" + sMyFile);

		Portal.Execute("Admin:GlobalModel:");
		//"codegen:generate:cgfile="C:\Program Files (x86)\WE-CIM\22.0\CodeGen\TRUMPF2020_DNest.java",ncfile="C:\Program Files (x86)\WE-CIM\22.0\CNC\07.29.2021.S.0.030#301.lst",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=2,Sticky=1,BiDir=1,Seq_Opt=2,AllHolesFirst=1,HolesByToolOrder=1,ByCompletePart=2,HolesAcrossLocalNest=0"

		//Msg.Display("codegen:generate:cgfile=" + QStr + "C:\\Program Files (x86)\\WE-CIM\\22.0\\CodeGen\\TRUMPF2020_DNest.java" + QStr + ",ncfile=" + sMyFile + ",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=2,Sticky=1,BiDir=1,Seq_Opt=2,AllHolesFirst=1,HolesByToolOrder=1,ByCompletePart=2,HolesAcrossLocalNest=0");
		//Portal.Execute("codegen:generate:cgfile=\"C:\\Program Files (x86)\\WE-CIM\\22.0\\CodeGen\\TRUMPF2020_DNest.java\",ncfile=\"" + sMyFile + \"",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=2,Sticky=1,BiDir=1,Seq_Opt=2,AllHolesFirst=1,HolesByToolOrder=1,ByCompletePart=2,HolesAcrossLocalNest=0");

		if(DEBUG) Msg.Display("codegen:generate:cgfile="+ QStr + DXFPostPath + QStr + ",ncfile=" + QStr + sMyFile + QStr + ",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=2,Sticky=1,BiDir=1,Seq_Opt=2,AllHolesFirst=1,HolesByToolOrder=1,ByCompletePart=2,HolesAcrossLocalNest=0");
		Portal.Execute("codegen:generate:cgfile="+ QStr + DXFPostPath + QStr + ",ncfile=" + QStr + sMyFile + QStr + ",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=2,Sticky=1,BiDir=1,Seq_Opt=2,AllHolesFirst=1,HolesByToolOrder=1,ByCompletePart=2,HolesAcrossLocalNest=0");
		//Portal.Execute("codegen:generate:cgfile="+ QStr + "C:\\Program Files (x86)\\WE-CIM\\22.0\\CodeGen\\TRUMPF2020_DNest.java"+ QStr + ",ncfile=" + QStr + sMyFile + QStr + ",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=2,Sticky=1,BiDir=1,Seq_Opt=2,AllHolesFirst=1,HolesByToolOrder=1,ByCompletePart=2,HolesAcrossLocalNest=0");
		Portal.Execute("Admin:GlobalModel:");


		//Portal.Execute("codegen:generate:cgfile=\"C:\\Program Files (x86)\\WE-CIM\\22.0\\CodeGen\\TRUMPF2020_D.java\",ncfile=\"c:\\Program Files\\WE-CIM\\22.0\\cnc\\01234.cnc\",Subs=0,adv=0,Optalgorithm=1,Slice_Opt=2,Sticky=10,BiDir=1,Seq_Opt=0");
	}

	private String cgfile;

	private String QStr = Character. toString((char)34);
}
