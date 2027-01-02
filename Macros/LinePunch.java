// mac.tool|int|Tool No|82


import Weng.System.*;
import Weng.Math.*;
import Weng.Modeler.*;
import Weng.Geometry.*;
import java.util.*;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.io.*;
import java.applet.*;
import javax.swing.event.*;
import java.util.Locale;



public class LinePunch implements WengMacro
{
	
	public LinePunch()
	{
	}

	// This method is used by the Macro/Execute menu,
	// and applies REC toolpath the users selection set.		
	public void main()
	{
		try
		{
			LinePunch lp = new LinePunch();
		
			lp.Execute();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	// This method is used by CadDriver.java
	public void Execute()
	{	


		DbCurve dbCurve = null;
		DbEntity dbEntity = null;
		DbTool	dbTool;
		DbHole		dbHole;	
		Arc arc = null;				
		double dlradius, tol, xval, yval;
		int count, indx, type;
		double rot = 0;
		double rotB = 0;				
		double twid = 0.0;
		double tlen = 0.0;
		double aang = 0.0;		
		Line line;		
		Weng.Geometry.Point cp = null;
		Weng.Geometry.Point sp = null;
		Weng.Geometry.Point ep = null;
		double sp2;
		double ep2;		
		
		Weng.Geometry.Point mp = null;		
		Weng.Geometry.Point Ppoint = null;
		String RadType;
		
		int Ptool = Model.IntGet("mac.tool");
		dbTool = Model.ToolByStation( Ptool );
		int ttype = dbTool.IntGet( "Type_ID" );	
//		Msg.Display( "Type  :"+ ttype);				
		if(ttype == 16)
		{
			twid = dbTool.DoubleGet("Width");
			tlen = dbTool.DoubleGet("Width");			
		}
		else if(ttype == 17)
		{
			tlen = dbTool.DoubleGet("Width");
			twid = dbTool.DoubleGet("Length");
		}	
		else if(ttype == 29)
		{
			tlen = dbTool.DoubleGet("Width");
			twid = dbTool.DoubleGet("Length");
//			aang = 25.5332 + 180;//ceemco
//			aang = 25.641;	
			aang = 22.5 + 90;	
		}	
		Frame frame;
		frame = new Frame();
  //  int align = FlowLayout.LEFT;    // or LEFT, RIGHT
//    JPanel panel = new JPanel(new FlowLayout(align));            
        
//    frame.getContentPane().add(panel);
   // frame.setSize(250, 150);
    //frame.setVisible(true);  		
		
		
		

		Object[] possibilities = {"End Right", "End Left", "Start Right", "Start Left"};
		String s = (String)JOptionPane.showInputDialog(
        		 frame,
                "Locate Punch:",
                "Customized Dialog",
                JOptionPane.PLAIN_MESSAGE,
                null,
                possibilities,
                "End Right");
                

//      frame.getContentPane().add(s);        	
          
                                
		
		count = Selector.Count();
		for (indx = 0; indx < count; ++indx)
		{

			dbEntity = Selector.Get( indx );					
			dbCurve = DbCurve.DbCurve( dbEntity);

			ep = dbCurve.EndPt();		
			sp = dbCurve.StartPt();
			mp = dbCurve.MidPt();			
			line = new Line(sp,ep);
			
			rot = line.StartTan().Radians()*Const.RAD2DEG;	
			
			ep2 = twid/2;
			sp2 = tlen/2;
			Weng.Geometry.Point ptA = new Weng.Geometry.Point( 0, 0, 0. );
			Weng.Geometry.Point ptB = new Weng.Geometry.Point( ep2, sp2, 0. );
			line = new Line(ptA,ptB);
			
			rotB = line.StartTan().Radians()*Const.RAD2DEG;							
			double loc = line.ArcLen();
	

						
			if (s.equalsIgnoreCase("End Right") ) 
			{
				Ppoint = ep.Relative(rot - 180 + rotB,loc);
				xval = Ppoint.X();
				yval = Ppoint.Y();				
				if(ttype == 29)
				{
					aang = aang + 315;	
				}		
				dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );	
				dbHole.Tool(dbTool);
				dbHole.DoubleSet( "orient", rot +aang );				
		
			}
			else if	(s.equalsIgnoreCase("End Left") ) 
			{
				Ppoint = ep.Relative(rot - 180 - rotB,loc);
				xval = Ppoint.X();
				yval = Ppoint.Y();	
				
				if(ttype == 29)
				{
					aang = aang + 135;	
				}			
							
		
				dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );	
				dbHole.Tool(dbTool);
				dbHole.DoubleSet( "orient", rot -aang );					
				    
		
			}	
			else if	(s.equalsIgnoreCase("Start Right") ) 
			{
				Ppoint = sp.Relative(rot - rotB,loc);
				xval = Ppoint.X();
				yval = Ppoint.Y();				
				if(ttype == 29)
				{
					aang = aang -180;	
				}		
				dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );	
				dbHole.Tool(dbTool);
				dbHole.DoubleSet( "orient", rot +aang );					  
		
			}	
			else if	(s.equalsIgnoreCase("Start Left") ) 
			{
				Ppoint = sp.Relative(rot + rotB,loc);
				xval = Ppoint.X();
				yval = Ppoint.Y();				
		
				dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );	
				dbHole.Tool(dbTool);
				dbHole.DoubleSet( "orient", rot -aang );					    
		
			}				
			

		}
	frame.setVisible(false);	
	
	}



}
