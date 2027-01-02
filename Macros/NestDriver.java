
import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Geometry.Point;
import Weng.Geometry.Line;
import Weng.Geometry.Arc;
import java.util.Vector;
import java.util.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.sql.*;



//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// NestDriver.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
public class NestDriver implements WengMacro
{
	static private final boolean DEBUG = false; // Set to "true" to test!

	public void main()
	{
				
		try
		{							

			if (DEBUG) Msg.Display( "NestDriver.java is running" );
			String nExplodePattern;
			String DOUBLE_QUOTE = "\"";
			nExplodePattern = Model.StringGet("Explode_Pattern");
//			Msg.Display("explode " + nExplodePattern);
			FileName fn = new FileName();
			String srcName = Model.StringGet("Projnum");										
			fn.Execute();			
			String mach = Model.StringGet("MachCfg");
			//admin:errors:errors=3, debug=3
			String	mm2Path;
			mm2Path = Model.StringGet("ProjNum");
			
//			double cl1 = Model.DoubleGet("Clamp1Pos");
//			double cl2 = Model.DoubleGet("Clamp2Pos");			
			double dy = Model.DoubleGet("Width") ;
			double dx = Model.DoubleGet("Length") ;	
			double dz = Model.DoubleGet("Thickness");
			

//			Msg.Display("mach outside " + mach);
								
			if ( mach.equalsIgnoreCase("TruPunch 1000"))	
			{
//				Portal.Execute("Pattern:Explode:all=1");
				DbTool layer =	new DbTool( "Cutback" );				
				int indx, jndx;
				int	count, size;				
				Selector.Flush();
				Selector.All( true );
				Selector.Line( true);
				Selector.AddAllRefsTo( layer );																		
				DbEntity dbEntity;	
				count = Selector.Count();
//					Msg.Display("count name " + count);
				int clamp1, clamp2, clamp3, clamp4;

				Model.IntSet("mac.clamp1",5);
				Model.IntSet("mac.clamp2",11);
				Model.IntSet("mac.clamp3",20);						

				nExplodePattern = Model.StringGet("Explode_Pattern");												
				if(nExplodePattern.equalsIgnoreCase ("True"))
				{
					Portal.Execute("Pattern:Explode:all=1");
				}						
			
				
				for (indx = 0; indx < count; ++indx)
				{
					dbEntity = Selector.Get( indx );				
					DbCurve dbCurve = DbCurve.DbCurve( dbEntity);
					Point gapstart = dbCurve.StartPt();
					double newx = gapstart.X();	
					if((newx / dx) < .75)
					{
								layer =	new DbTool( "Cutback" );				
//								int indx, jndx;
//								int	count, size;				
								Selector.Flush();
								Selector.All( true );
								Selector.Line( true);
								Selector.AddAllRefsTo( layer );																		
				//				DbEntity dbEntity;	
								count = Selector.Count();
				//					Msg.Display("count name " + count);					
								for (indx = 0; indx < count; ++indx)
								{
									DbProfile dbProfile = null;	
									DbFeature dbFeature = null;	
									dbCurve = null;							
									double offsetAmt = 0;
									int offsetDirection = 1;		
									double sharpAngle = 90;
									double wallAllowance = 0;
									double zLevel = 0;
									int cutSide = 2;
									double len, feed; 
									dbEntity = Selector.Get( indx );				
									dbCurve = DbCurve.DbCurve( dbEntity);
									
									gapstart = dbCurve.StartPt();
									double newy = gapstart.Y();
									gapstart.Y(newy - 2);
									dbCurve.StartPt(gapstart);
									Point gapend = dbCurve.EndPt();	
									double newe = gapend.Y();
									gapend.Y(newe + 2);
									dbCurve.EndPt(gapend);				
									int curveid = dbCurve.Id();
									newx = gapstart.X();				
								}		
						
						DbTool mydbTool = Model.ToolByStation( 36700001 );
						dbEntity.StringSet( "Cutback", "1" );																
						int toolid = mydbTool.Id();
						Portal.Execute("attrib:updatelayer:layer=" + toolid);
//						Portal.Execute("admin:commit:");
						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;								
						zone_id = Portal.IntGet("id");
						Portal.Execute( "Feature:Modify: id=" + zone_id + ",selected=1");
//						Portal.Execute( "admin:commit:"	);
						Portal.Execute("file:mergemm2: file=\"v:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");										
					}
				}
				srcName = Model.StringGet("Projnum");
				indx = srcName.lastIndexOf('.');

				String type = Model.StringGet("mac.type");				
				String reg_folder = Registry.REGROOT + "\\Fabrication\\FileOpen";
				String Code_folder = Registry.REGROOT + "\\CodeGeneration";				
				String dstName = srcName.substring( 0, indx ) + ".LST";
				String code = "v:\\Program Files (x86)\\WE-CIM\\22.0\\Codegen\\TruMatic_1000_D.java";			
				Registry.StringPut(Code_folder,"JavaFile", code);
				Registry.StringPut(Code_folder,"JavaFile", code);
				String mycgfile = "v:\\Program Files (x86)\\WE-CIM\\22.0\\Codegen\\TruMatic_1000_D.java";
				Model.StringSet("cgfile", mycgfile);
				Registry.StringPut(reg_folder,"LastCNC", dstName);	
				Registry.StringPut(reg_folder,"LastCNC", dstName);		
				Model.StringSet("ncfile", dstName);						
				Model.StringSet("ncfile", dstName);								
				Model.DoubleSet("mac.ycut", (dy/2));
				Model.DoubleSet("mac.xcut", (dx/2));
						
			}		
			
			else if (mach.equalsIgnoreCase ("Trumpf_600_RTT"))	
			{
				
//				Portal.Execute("Pattern:Explode:all=1");

				nExplodePattern = Model.StringGet("Explode_Pattern");												
				if(nExplodePattern.equalsIgnoreCase ("True"))
				{
					Portal.Execute("Pattern:Explode:all=1");
				}
		
				Msg.DiagnosticsEnable(DEBUG);
				
				Msg.Diagnostic("NestDriver.java started.");
				
				mm2Path = Model.StringGet("ProjNum");
				
				Model.IntSet("mac.clamp1", 5);
				Model.IntSet("mac.clamp2", 12);
				Model.IntSet("mac.clamp3", 20);	
				mm2Path = Model.StringGet("ProjNum");
	
				DbTool layer =	new DbTool( "Cutback" );				
				int indx, jndx;
				int	count, size;				
				Selector.Flush();
				Selector.All( true );
				Selector.Line( true);
				Selector.AddAllRefsTo( layer );																		
				DbEntity dbEntity;	
				count = Selector.Count();
//					Msg.Display("count name " + count);					
				for (indx = 0; indx < count; ++indx)
				{
					DbProfile dbProfile = null;	
					DbFeature dbFeature = null;	
					DbCurve  dbCurve = null;							
					double offsetAmt = 0;
					int offsetDirection = 1;		
					double sharpAngle = 90;
					double wallAllowance = 0;
					double zLevel = 0;
					int cutSide = 2;
					double len, feed; 
					dbEntity = Selector.Get( indx );				
					dbCurve = DbCurve.DbCurve( dbEntity);
					
					Point gapstart = dbCurve.StartPt();
					double newy = gapstart.Y();
					gapstart.Y(newy - 1);
					dbCurve.StartPt(gapstart);
					Point gapend = dbCurve.EndPt();	
					double newe = gapend.Y();
					gapend.Y(newe + 1);
					dbCurve.EndPt(gapend);				
					int curveid = dbCurve.Id();
					double newx = gapstart.X();	
					if((newx / dx) < .75)
					{
							
						DbTool mydbTool = Model.ToolByStation( 3742 );		
						feed = mydbTool.DoubleGet("Length") * .85;
						dbFeature = Toolpath.Profile( dbCurve, mydbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
						FeedrateApply( dbFeature, feed );						
						Selector.AddAllRefsTo( dbCurve );	
						dbEntity.StringSet( "Cutback", "1" );																
						int toolid = mydbTool.Id();
						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;								
						zone_id = Portal.IntGet("id");
						Portal.Execute( "Feature:Modify: id=" + zone_id + ",selected=1");
//						Portal.Execute( "admin:commit:"	);
						Portal.Execute("file:mergemm2: file=\"v:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");						    	
										
					}
				}	



							
			}			
							
				else if (mach.equalsIgnoreCase ("Trumpf_600_G"))	
			{

				nExplodePattern = Model.StringGet("Explode_Pattern");												
				if(nExplodePattern.equalsIgnoreCase ("True"))
				{
					Portal.Execute("Pattern:Explode:all=1");
				}
				
//				Portal.Execute("Pattern:Explode:all=1");
		
				Msg.DiagnosticsEnable(DEBUG);
				
				Msg.Diagnostic("NestDriver.java started.");
				
				mm2Path = Model.StringGet("ProjNum");
				
				Model.IntSet("mac.clamp1", 5);
				Model.IntSet("mac.clamp2", 12);
				Model.IntSet("mac.clamp3", 20);	
				mm2Path = Model.StringGet("ProjNum");
				Portal.Execute( "Create:Clamp: num=3,x1=245,y1=0,x2=1155,y2=0,x3=2195,y3=0");		
				DbTool layer =	new DbTool( "Cutback" );				
				int indx, jndx;
				int	count, size;				
				Selector.Flush();
				Selector.All( true );
				Selector.Line( true);
				Selector.AddAllRefsTo( layer );																		
				DbEntity dbEntity;	
				count = Selector.Count();
//					Msg.Display("count name " + count);					
				for (indx = 0; indx < count; ++indx)
				{
					DbProfile dbProfile = null;	
					DbFeature dbFeature = null;	
					DbCurve  dbCurve = null;							
					double offsetAmt = 0;
					int offsetDirection = 1;		
					double sharpAngle = 90;
					double wallAllowance = 0;
					double zLevel = 0;
					int cutSide = 2;
					double len, feed; 
					dbEntity = Selector.Get( indx );				
					dbCurve = DbCurve.DbCurve( dbEntity);
					
					Point gapstart = dbCurve.StartPt();
					double newy = gapstart.Y();
					gapstart.Y(newy - 1);
					dbCurve.StartPt(gapstart);
					Point gapend = dbCurve.EndPt();	
					double newe = gapend.Y();
					gapend.Y(newe + 1);
					dbCurve.EndPt(gapend);				
					int curveid = dbCurve.Id();
					double newx = gapstart.X();	
					if((newx / dx) < .75)
					{
							
						DbTool mydbTool = Model.ToolByStation( 3742 );		
						feed = mydbTool.DoubleGet("Length") * .85;
						dbFeature = Toolpath.Profile( dbCurve, mydbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
						FeedrateApply( dbFeature, feed );						
						Selector.AddAllRefsTo( dbCurve );	
						dbEntity.StringSet( "Cutback", "1" );																
						int toolid = mydbTool.Id();
						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;								
						zone_id = Portal.IntGet("id");
						Portal.Execute( "Feature:Modify: id=" + zone_id + ",selected=1");
//						Portal.Execute( "admin:commit:"	);
						Portal.Execute("file:mergemm2: file=\"v:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");						    	
										
					}
				}	

//			GetPDBSetupInfo ();

							
			}		
			else if (mach.equalsIgnoreCase ("Trumpf_600"))	
			{
							
				nExplodePattern = Model.StringGet("Explode_Pattern");												
				if(nExplodePattern.equalsIgnoreCase ("True"))
				{
					Portal.Execute("Pattern:Explode:all=1");
				}		
				Msg.DiagnosticsEnable(DEBUG);
				
				Msg.Diagnostic("NestDriver.java started.");
				
				mm2Path = Model.StringGet("ProjNum");
				
				Model.IntSet("mac.clamp1", 5);
				Model.IntSet("mac.clamp2", 12);
				Model.IntSet("mac.clamp3", 20);	
				mm2Path = Model.StringGet("ProjNum");
				Portal.Execute( "Create:Clamp: num=3,x1=245,y1=0,x2=1155,y2=0,x3=2195,y3=0");	
													
	
				DbTool layer =	new DbTool( "Cutback" );				
				int indx, jndx;
				int	count, size;				
				Selector.Flush();
				Selector.All( true );
				Selector.Line( true);
				Selector.AddAllRefsTo( layer );																		
				DbEntity dbEntity;	
				count = Selector.Count();
//					Msg.Display("count name " + count);					
				for (indx = 0; indx < count; ++indx)
				{
					DbProfile dbProfile = null;	
					DbFeature dbFeature = null;	
					DbCurve  dbCurve = null;							
					double offsetAmt = 0;
					int offsetDirection = 1;		
					double sharpAngle = 90;
					double wallAllowance = 0;
					double zLevel = 0;
					int cutSide = 2;
					double len, feed; 
					dbEntity = Selector.Get( indx );				
					dbCurve = DbCurve.DbCurve( dbEntity);
					
					Point gapstart = dbCurve.StartPt();
					double newy = gapstart.Y();
					gapstart.Y(newy - 1);
					dbCurve.StartPt(gapstart);
					Point gapend = dbCurve.EndPt();	
					double newe = gapend.Y();
					gapend.Y(newe + 1);
					dbCurve.EndPt(gapend);				
					int curveid = dbCurve.Id();
					double newx = gapstart.X();	
					if((newx / dx) < .75)
					{
							
						DbTool mydbTool = Model.ToolByStation( 3742 );		
						feed = mydbTool.DoubleGet("Length") * .85;
						dbFeature = Toolpath.Profile( dbCurve, mydbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
						FeedrateApply( dbFeature, feed );						
						Selector.AddAllRefsTo( dbCurve );	
						dbEntity.StringSet( "Cutback", "1" );																
						int toolid = mydbTool.Id();
						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;								
						zone_id = Portal.IntGet("id");
						Portal.Execute( "Feature:Modify: id=" + zone_id + ",selected=1");
//						Portal.Execute( "admin:commit:"	);
//						Portal.Execute("file:mergemm2: file=\"v:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");						    	
										
					}
				}	



							
			}
			else if ( mach.equalsIgnoreCase("Trumpf_5000R") )	
			{	
			
//				Portal.Execute("Pattern:Explode:all=1");
				nExplodePattern = Model.StringGet("Explode_Pattern");												
				if(nExplodePattern.equalsIgnoreCase ("True"))
				{
					Portal.Execute("Pattern:Explode:all=1");
				}		
				Msg.DiagnosticsEnable(DEBUG);
				
				Msg.Diagnostic("NestDriver.java started.");
				
				mm2Path = Model.StringGet("ProjNum");	
									
							

				Model.IntSet("mac.clamp1", 4);
				Model.IntSet("mac.clamp2", 10);
				Model.IntSet("mac.clamp3", 16);	
				Model.IntSet("mac.clamp4", 22);	
				Model.StringSet("_ctgc", "v:\\CTG\\5000clamp.ctg");							
				Model.StringSet("Clamp_CTG", "v:\\CTG\\5000clamp.ctg");	 
				Model.StringSet("_ctgh", "");					             
				Portal.Execute( "Create:Clamp: num=4,x1=340,y1=0,x2=1120,y2=0,x3=1900,y3=0,x4=2680,y4=0");	
				DbTool layer =	new DbTool( "Cutback" );				
				int indx, jndx;
				int	count, size;				
				Selector.Flush();
				Selector.All( true );
				Selector.Line( true);
				Selector.AddAllRefsTo( layer );																		
				DbEntity dbEntity;	
				count = Selector.Count();
				//Msg.Display("count name " + count);
				
				
				
									
				for (indx = 0; indx < count; ++indx)
				{
					DbProfile dbProfile = null;	
					DbFeature dbFeature = null;	
					DbCurve  dbCurve = null;							
					double offsetAmt = 0;
					int offsetDirection = 1;		
					double sharpAngle = 90;
					double wallAllowance = 0;
					double zLevel = 0;
					int cutSide = 2;
					double len, feed; 
					dbEntity = Selector.Get( indx );				
					dbCurve = DbCurve.DbCurve( dbEntity);
					
					Point gapstart = dbCurve.StartPt();
					double newy = gapstart.Y();
					gapstart.Y(newy - 1);
					dbCurve.StartPt(gapstart);
					Point gapend = dbCurve.EndPt();	
					double newe = gapend.Y();
					gapend.Y(newe + 1);
					dbCurve.EndPt(gapend);				
					int curveid = dbCurve.Id();
					double newx = gapstart.X();	
					if((newx / dx) < .75)
					{
						DbTool mydbTool;	
//						if(dz < 2.9)
//						{
							 mydbTool = Model.ToolByStation( 3742 );
//						}	 	
						if(dz > 2.9)
						{
							 mydbTool = Model.ToolByStation( 3745 );	
						}	 									
						feed = mydbTool.DoubleGet("Length") * .85;
						dbFeature = Toolpath.Profile( dbCurve, mydbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
						FeedrateApply( dbFeature, feed );						
						Selector.AddAllRefsTo( dbCurve );	
						dbEntity.StringSet( "Cutback", "1" );																
						int toolid = mydbTool.Id();
						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;								
						zone_id = Portal.IntGet("id");
						Portal.Execute( "Feature:Modify: id=" + zone_id + ",selected=1");
//						Portal.Execute( "admin:commit:"	);
						Portal.Execute("file:mergemm2: file=\"v:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");						    	
										
					}
				}	
				
							
			}
				
			else if (mach.equalsIgnoreCase("Trumpf 2030"))	
			{
//			Msg.Display("mach " + mach);				
				DbTool layer =	new DbTool( "Cutback" );				
				int indx, jndx;
				int	count, size;				
				Selector.Flush();
				Selector.All( true );
				Selector.Line( true);
				Selector.AddAllRefsTo( layer );																		
				DbEntity dbEntity;	
				count = Selector.Count();
//					Msg.Display("count name " + count);					
				for (indx = 0; indx < count; ++indx)
				{
					dbEntity = Selector.Get( indx );				
					DbCurve dbCurve = DbCurve.DbCurve( dbEntity);
					Point gapstart = dbCurve.StartPt();
					double newx = gapstart.X();	
					if((newx / dx) < .75)
					{
						DbTool mydbTool = Model.ToolByStation( 100 );
						dbEntity.StringSet( "Cutback", "1" );																
						int toolid = mydbTool.Id();
						Portal.Execute("attrib:updatelayer:layer=" + toolid);
//						Portal.Execute("admin:commit:");
						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;								
						zone_id = Portal.IntGet("id");
						Portal.Execute( "Feature:Modify: id=" + zone_id + ",selected=1");
//						Portal.Execute( "admin:commit:"	);
						Portal.Execute("file:mergemm2: file=\"v:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");										
					}
				}
				Model.DoubleSet("mac.ycut", (dy/2));
				Model.DoubleSet("mac.xcut", (dx/2));									
			}			
			else
			{
				
			}
			
			
			
			
			
						
		CommandMove Cmove = new CommandMove();			
		Cmove.Execute();
		
		CommandSize Csize = new CommandSize();
		Csize.Execute();		
		
//		Msg.Display("count name " +mm2Path );									
		Model.ExportMM2( mm2Path );		
										
		fn.Execute();
		
				
		
											
		}
		
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
		
	}
	
	private void GetPDBSetupInfo ()
	{
		AccessDb	db;
		AccessQuery	query;
		String		sql;
		String PDBPath;
		String position1;
		String DOUBLE_QUOTE = "\"";
		
		//sql = "UPDATE [Setup] set [Setup].[VBValue] = '" & sTempString & "' Where ([setup].[DialogDisplay] =Clamp Locations " )"
		position1 = "Clamps 123";
			// + Model.IntGet("mac.clamp1") + Model.IntGet("mac.clamp2") + Model.IntGet("mac.clamp3");
		

		PDBPath = Registry.StringGet("Computer\\HKEY_CURRENT_USER\\Software\\WE-CIM\\24.0\\Fabrication\\FileOpen","LastPDB");
//		PDBPath = Registry.StringGet( Registry.REGROOT + "\\Fabrication\\FileOpen", "LastPDB");	
          try

               {
               					

             Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
//				Msg.Display("Test: " );	
              Connection connection= DriverManager.getConnection("jdbc:ucanaccess://PDBPath");
  //            Msg.Display("PDB: " + PDBPath );

              System.out.println("Connected Successfully");

              //Using SQL UPDATE query to update data in the table
              //sql = "UPDATE [Setup] SET [VBValue] = 'myclamps' WHERE [DialogDisplay] = Clamp Locations";	

              PreparedStatement preparedStatement=connection.prepareStatement("update Setup set VBValue=? where DialogDisplay=?");

              preparedStatement.setString(1,"Greg123");


              preparedStatement.executeUpdate();
              System.out.println("data updated successfully");			
	          }

          catch(Exception e){

              System.out.println("Error in connection");

 

          }		
			
			
			
				



	}
	
	private void FeedrateApply( DbContainer dbContainer, double feed )
	{
		DbEntity	dbEntity;
		int	count, indx;
		
		if (dbContainer != null)
		{
			count = dbContainer.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbEntity = dbContainer.Get(indx);
				
			
				if (dbEntity.Type() == Const.FEATURE || dbEntity.Type() == Const.PROFILE )
				{
					FeedrateApply( DbContainer.DbContainer( dbEntity ), feed );
				}
				else
				{
					dbEntity.DoubleSet( "feed", feed );
				}
			}
		}
	}	
	
	
}
