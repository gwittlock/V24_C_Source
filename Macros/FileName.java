
import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;

public class FileName implements WengMacro
{
	String currentWorkingDir = System.getProperty("user.dir");
	String ver = currentWorkingDir.substring(30,34);
	public FileName()
	{
		
	}	
		
	
	public void main()
	{
		try
		{
			FileName fn = new FileName();		

			fn.Execute();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}		
	
	
	
	
	public void Execute()	
	{
		String		reg_folder;
		String		Code_folder;		
		DbFeature	workzone;
		DbEntity	dbEntity;
		String		cmd;
		String		Addcmd;	
		String 		mycgfile;	
		double		zoneBottom;
		double		zoneLeft;
		double		zoneRight;
		double		zoneTop;
		int			zoneNum;
		int			id;
//		File	srcFile;
		OutSys output = null;

//		reg_folder = Registry.REGROOT + "\\Fabrication\\FileOpen";
		reg_folder = "SOFTWARE\\WE-CIM\\23.0\\Fabrication\\FileOpen";		
		Code_folder = Registry.REGROOT + "\\CodeGeneration";
//		Msg.Display("regedit Foobar " + reg_folder);		
		
		try
		{
			String	srcName;
			String	dstName;
			String	code = null;
			int		indx = 0;
			int	eindex;
String fname = Registry.StringGet(reg_folder,"CurrFile");
//Msg.Display("file name:" + fname);			
Portal.Execute("file:exportmm2: file=\""+ fname	+ "\"");			
			String mach = Model.StringGet("MachCfg");		
			srcName = Model.StringGet("Projnum");
			indx = srcName.lastIndexOf('.');

			String type = Model.StringGet("mac.type");
			String mypath = CMDB.Path();
			eindex = mypath.lastIndexOf('0') + 1;
			mypath = mypath.substring( 0, eindex ) + "\\Codegen\\";

//				Msg.Display("we got here-----id " + srcName );
			
				int PeriodPos = srcName.indexOf('.');
				int SlashPos = srcName.lastIndexOf('\\') + 1;
				String CNCFileName = srcName.substring(SlashPos,PeriodPos);			
			
//			Msg.Display("we got here-----id " + mach );										

							
			if ( mach.equalsIgnoreCase("Trumpf 2030") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf2030.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf2030.java";
				Model.StringSet("cgfile", mycgfile);											
			}
			else if ( mach.equalsIgnoreCase("Trumpf 2030 Formed") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf2030.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf2030.java";
				Model.StringSet("cgfile", mycgfile);											
			}			
			else if ( mach.equalsIgnoreCase("NewIdeal") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\newIdeal.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\newIdeal.java";
				Model.StringSet("cgfile", mycgfile);											
			}
			else if ( mach.equalsIgnoreCase("TS8H") )
			{
				dstName = srcName.substring( 0, indx ) + "";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TsHRollForm.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TsHRollForm.java";
				Model.StringSet("cgfile", mycgfile);											
			}										
			else if ( mach.equalsIgnoreCase("Ideal") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Ideal.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Ideal.java";
				Model.StringSet("cgfile", mycgfile);											
			}
			else if ( mach.equalsIgnoreCase("S4_1463") )			
			{
				dstName = srcName.substring( 0, indx ) + ".S4";
//				V:\Program Files (x86)\WE-CIM\" + ver + "\CodeGen
//				Msg.Display("regedit Foobar " + reg_folder);
				code = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\CodeGen\\Salvagnini_MM_1463.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\CodeGen\\Salvagnini_MM_1463.java";
				Model.StringSet("cgfile", mycgfile);			
									
			}
			else if ( mach.equalsIgnoreCase("S4_698") )			
			{
				dstName = srcName.substring( 0, indx ) + ".S4";
//				V:\Program Files (x86)\WE-CIM\" + ver + "\CodeGen
//				Msg.Display("regedit Foobar " + reg_folder);
				code = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\CodeGen\\Salvagnini_MM_698.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\CodeGen\\Salvagnini_MM_698.java";
				Model.StringSet("cgfile", mycgfile);			
									
			}								
			else if ( mach.equalsIgnoreCase("VIP Tools") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_200.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_200.java";
				Model.StringSet("cgfile", mycgfile);												
			}
			else if ( mach.equalsIgnoreCase("All Tools") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_200.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_200.java";
				Model.StringSet("cgfile", mycgfile);												
			}			
			else if ( mach.equalsIgnoreCase("TC 500") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_500.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_500.java";
				Model.StringSet("cgfile", mycgfile);												
			}
			else if ( mach.equalsIgnoreCase("Trumpf_500") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_500.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_500.java";
				Model.StringSet("cgfile", mycgfile);												
			}			
			else if ( mach.equalsIgnoreCase("TC600") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TRUMPF_600.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TRUMPF_600.java";
				Model.StringSet("cgfile", mycgfile);												
			}
			else if ( mach.equalsIgnoreCase("TC600/500") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600.java";
				Model.StringSet("cgfile", mycgfile);												
			}
			else if ( mach.equalsIgnoreCase("TruPunch 1000") )
			{
				dstName = srcName.substring( 0, indx ) + ".LST";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TruMatic_1000_L.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TruMatic_1000_L.java";
				Model.StringSet("cgfile", mycgfile);
; 																			
			}
			else if ( mach.equalsIgnoreCase("Trumpf_5000R") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_5000R.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_5000R.java";
				Model.StringSet("cgfile", mycgfile);
//				Msg.Display("code " + code);
; 																			
			}						
			else if ( mach.equalsIgnoreCase("TruPunch 6000") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TruMatic_6000_L.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\TruMatic_6000_L.java";
				Model.StringSet("cgfile", mycgfile);
//				Msg.Display("code " + code);
; 																			
			}
			else if ( mach.equalsIgnoreCase("Trumpf_5000R_Single") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_5000R.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_5000R.java";
				Model.StringSet("cgfile", mycgfile);
//				Msg.Display("code " + code);
; 																			
			}						
			else if ( mach.equalsIgnoreCase("Trumpf_600") )
			{
				
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600.java";
//				Msg.Display("we got here-----id " + code );		
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600.java";
				Model.StringSet("cgfile", mycgfile);												
			}
			else if ( mach.equalsIgnoreCase("Trumpf_600_G") )
			{
				Portal.Execute("admin:regen:");										
				Model.DoubleSet("cg.xload", 0.0);
				Model.DoubleSet("cg.yload", 150.0);	
				Model.IntSet("cg.spin", 1650);
//				Msg.Display("material table: " +MatlTable());
				Portal.Execute("model:stockupdate: dx=" + MatlLen() + ",dy=" + MatlWid() + ",dz=" +MatlThk() + ",wp=1");									
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600_G.java";
//				Msg.Display("we got here-----id " + code );		
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600_G.java";
				Model.StringSet("cgfile", mycgfile);												
			}						
			else if ( mach.equalsIgnoreCase("Laser-Only") )
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				mycgfile = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf_600.java";
				Model.StringSet("cgfile", mycgfile);												
			}						
			else
			{
				dstName = srcName.substring( 0, indx ) + ".CNC";
//				code = "v:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Codegen\\Trumpf600L1.java";			
//				Registry.StringPut(Code_folder,"JavaFile", code);								
			}	
//			dstName = srcName.substring( 0, indx ) + ".S4";
			
			Registry.StringPut(reg_folder,"LastCNC", dstName);		
			Model.StringSet("ncfile", dstName);
			Registry.StringPut(reg_folder,"LastCNC", dstName);		
			Model.StringSet("ncfile", dstName);
			Registry.StringPut(Code_folder,"JavaFile", code);
			if ( mach.equalsIgnoreCase("S4_1463") )			
			{
//				Msg.Display("regedit Foobar " + reg_folder);			
				dstName = "V:\\Salvagnini\\S4_1463\\production\\We-Cim\\" + CNCFileName + ".S4" ;
				Registry.StringPut(reg_folder,"LastCNC", dstName);		
				Model.StringSet("ncfile", dstName);
				Registry.StringPut(reg_folder,"LastCNC", dstName);		
				Model.StringSet("ncfile", dstName);											
			}
			if ( mach.equalsIgnoreCase("S4_698") )			
			{
//				Msg.Display("regedit Foobar " + reg_folder);			
				dstName = "V:\\Salvagnini\\S4_698\\production\\We-Cim\\" + CNCFileName + ".S4" ;
				Registry.StringPut(reg_folder,"LastCNC", dstName);		
				Model.StringSet("ncfile", dstName);
				Registry.StringPut(reg_folder,"LastCNC", dstName);		
				Model.StringSet("ncfile", dstName);											
			}														
//		Msg.Display("code--- " + code + " mach "+ mach);			
			
		}
		
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "Failed." );
		}
	
	}
	private double MatlLen()
	{
		AccessDb	db;
		AccessQuery	query = null;
		String material = Model.StringGet("MatCfg");
		int matcatid = Model.IntGet("MatCatID");
		int count;
		double matlen = 0;
		double matwid = 0;
		double matthk = 0;		
//		int mid = 0;

		String		sql;
		int indx;

		String cmdbpath = "c:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\CMDB.mdb";
			db = AccessDb.Create();
			if ( db.Open(cmdbpath) )
			{
				query = AccessQuery.Create( db );
//			String sql =  "Select SheetCups.* From SheetCups Where (SheetCups.Xloc < " + dx + " ) And (SheetCups.Xloc > 20.0) And (SheetCups.Yloc <" + dy + " )";			
	//		"SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";	
				sql = "SELECT * FROM [Material Inventory] WHERE ([ID]=" + matcatid + ")";
				query.Execute( sql );
				count = query.Count();
				for (indx = 0; indx < count; ++indx)
				{
					query.MoveIncr( ((indx == 0) ? 0 : 1) );
					matlen = query.DblGet("Length");
					matwid = query.DblGet("Width");
					matthk = query.DblGet("Thickness");
				}
//			Msg.Display( "dz-" + tbl);
				AccessQuery.Destroy( query );
			}
			db.Close();
			AccessDb.Destroy( db );
			AccessQuery.Destroy( query );


		return matlen;
	}
	private double MatlWid()
	{
		AccessDb	db;
		AccessQuery	query = null;
		String material = Model.StringGet("MatCfg");
		int matcatid = Model.IntGet("MatCatID");
		int count;
		double matlen = 0;
		double matwid = 0;
		double matthk = 0;		
//		int mid = 0;

		String		sql;
		int indx;

		String cmdbpath = "c:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\CMDB.mdb";
			db = AccessDb.Create();
			if ( db.Open(cmdbpath) )
			{
				query = AccessQuery.Create( db );
//			String sql =  "Select SheetCups.* From SheetCups Where (SheetCups.Xloc < " + dx + " ) And (SheetCups.Xloc > 20.0) And (SheetCups.Yloc <" + dy + " )";			
	//		"SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";	
				sql = "SELECT * FROM [Material Inventory] WHERE ([ID]=" + matcatid + ")";
				query.Execute( sql );
				count = query.Count();
				for (indx = 0; indx < count; ++indx)
				{
					query.MoveIncr( ((indx == 0) ? 0 : 1) );
					matlen = query.DblGet("Length");
					matwid = query.DblGet("Width");
					matthk = query.DblGet("Thickness");
				}
//			Msg.Display( "dz-" + tbl);
				AccessQuery.Destroy( query );
			}
			db.Close();
			AccessDb.Destroy( db );
			AccessQuery.Destroy( query );


		return matwid;
	}
	private double MatlThk()
	{
		AccessDb	db;
		AccessQuery	query = null;
		String material = Model.StringGet("MatCfg");
		int matcatid = Model.IntGet("MatCatID");
		int count;
		double matlen = 0;
		double matwid = 0;
		double matthk = 0;		
//		int mid = 0;

		String		sql;
		int indx;

		String cmdbpath = "c:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\CMDB.mdb";
			db = AccessDb.Create();
			if ( db.Open(cmdbpath) )
			{
				query = AccessQuery.Create( db );
//			String sql =  "Select SheetCups.* From SheetCups Where (SheetCups.Xloc < " + dx + " ) And (SheetCups.Xloc > 20.0) And (SheetCups.Yloc <" + dy + " )";			
	//		"SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";	
				sql = "SELECT * FROM [Material Inventory] WHERE ([ID]=" + matcatid + ")";
				query.Execute( sql );
				count = query.Count();
				for (indx = 0; indx < count; ++indx)
				{
					query.MoveIncr( ((indx == 0) ? 0 : 1) );
//					Material_Size(0)=query.dblgert9length);
					matwid = query.DblGet("Width");
					matthk = query.DblGet("Thickness");
				}
//			Msg.Display( "dz-" + tbl);
				AccessQuery.Destroy( query );
			}
			db.Close();
			AccessDb.Destroy( db );
			AccessQuery.Destroy( query );


		return matthk;
	}	
		
//		String s = (String) test_return(0);
//        int i = (int) test_return(1);
//                
//        System.out.println("String: " + s + "\nint: " + i);				
//		
//		static Object Material_Size(int which) {
//        double length = query.length;
//        double width = query.length;
//        double thickness = query.length;
//
//        if(which == 0) {
//            return s;
//        } else {
//            return i;
//        }
//    }


//    public static Collection getMterialSize()
//    {
//    	double matlen, metwid, matthk;
//    	
//    		db = AccessDb.Create();
//			if ( db.Open(cmdbpath) )
//			{
//				query = AccessQuery.Create( db );
////			String sql =  "Select SheetCups.* From SheetCups Where (SheetCups.Xloc < " + dx + " ) And (SheetCups.Xloc > 20.0) And (SheetCups.Yloc <" + dy + " )";			
//	//		"SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";	
//				sql = "SELECT * FROM [Material Inventory] WHERE ([ID]=" + matcatid + ")";
//				query.Execute( sql );
//				count = query.Count();
//				for (indx = 0; indx < count; ++indx)
//				{
//					query.MoveIncr( ((indx == 0) ? 0 : 1) );
//					matlen = query.DblGet("Length");
//					matwid = query.DblGet("Width");
//					matthk = query.DblGet("Thickness");
//				}
////			Msg.Display( "dz-" + tbl);
//				AccessQuery.Destroy( query );
//			}
//			db.Close();
//			AccessDb.Destroy( db );
//			AccessQuery.Destroy( query );
//    	
//  
// 
//        return new Collection(matlen, matwid, matthk);
//    }
// 
//    // Return multiple values from a method in Java
//    public static void main(String[] args)
//    {
//        Collection MaterialSize = getMterialSize();
// 		
// 		mylength = MaterialSize.get("Length")
//        System.out.println("The returned values are " + MaterialSize);
//        System.out.println("The collection size is " + MaterialSize.getSize());
//        System.out.println("The name field has value " + MaterialSize.get(0));
//    }
}
