// mac.ds|dbl|Start Distance|0
// mac.de|dbl|End Distance|0


import Weng.System.*;
import Weng.Math.UnitVec2d;
import Weng.Geometry.Point;
import Weng.Modeler.*;

// Extends/Shortens each end of all selected lines as specified.
public class LinesModify implements WengMacro
{
	public void main()
	{
		try

		{
			DbLine		dbLine;
			UnitVec2d	vec;
			Point		pt;
			double		distA, distB;
			int			count, indx;
			
			count = Selector.Count();
			if (count > 0)
			{
				distA = Model.DoubleGet("mac.ds");
				distB = Model.DoubleGet("mac.de");
				
				for (indx = 0; indx < count; ++indx)
				{
					dbLine = DbLine.DbLine( Selector.Get(indx) );
					if (dbLine != null)
					{
						vec = dbLine.StartTan();
						
						if (Math.abs(distA) > Const.SMALL)
						{
							pt = dbLine.StartPt();
							
							pt.X( pt.X() - (distA * vec.X()) );
							pt.Y( pt.Y() - (distA * vec.Y()) );
							
							dbLine.StartPt( pt );
						}
						
						if (Math.abs(distB) > Const.SMALL)
						{
							pt = dbLine.EndPt();
							
							pt.X( pt.X() + (distB * vec.X()) );
							pt.Y( pt.Y() + (distB * vec.Y()) );
							
							dbLine.EndPt( pt );
						}
					}
				}
			}
			
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}


