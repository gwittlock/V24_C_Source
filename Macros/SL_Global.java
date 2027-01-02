
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng2.*;


public class SL_Global implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		//Msg.Debug( true );

		try
		{
			int id = VarSys.IntGet( "ShapeLibID", -1 );

			switch(id)
			{
			case 9001:  SL_9001.Execute();  break;
			case 9002:  SL_9002.Execute();  break;
			case 9003:  SL_9003.Execute();  break;
			case 9004:  SL_9004.Execute();  break;
			case 9005:  SL_9005.Execute();  break;
			case 9006:  SL_9006.Execute();  break;
			case 9007:  SL_9007.Execute();  break;
			case 9008:  SL_9008.Execute();  break;
			case 9009:  SL_9009.Execute();  break;
			case 9010:  SL_9010.Execute();  break;
			case 9011:  SL_9011.Execute();  break;
			case 9012:  SL_9012.Execute();  break;
			case 9013:  SL_9013.Execute();  break;
			case 9014:  SL_9014.Execute();  break;
			case 9015:  SL_9015.Execute();  break;

			case 9101:  SL_9101.Execute();  break;
			case 9102:  SL_9102.Execute();  break;
			case 9103:  SL_9103.Execute();  break;
			case 9104:  SL_9104.Execute();  break;
			case 9105:  SL_9105.Execute();  break;
			case 9106:  SL_9106.Execute();  break;
			case 9107:  SL_9107.Execute();  break;
			case 9108:  SL_9108.Execute();  break;
			case 9109:  SL_9109.Execute();  break;
			case 9110:  SL_9110.Execute();  break;
			case 9111:  SL_9111.Execute();  break;
			case 9112:  SL_9112.Execute();  break;
			case 9113:  SL_9113.Execute();  break;

			case 9201:  SL_9201.Execute();  break;
			case 9202:  SL_9202.Execute();  break;
			case 9203:  SL_9203.Execute();  break;
			case 9204:  SL_9204.Execute();  break;
			case 9205:  SL_9205.Execute();  break;
			case 9206:  SL_9206.Execute();  break;
			case 9207:  SL_9207.Execute();  break;
			case 9208:  SL_9208.Execute();  break;
			case 9209:  SL_9209.Execute();  break;
			case 9210:  SL_9210.Execute();  break;
			case 9211:  SL_9211.Execute();  break;
			case 9212:  SL_9212.Execute();  break;
			case 9213:  SL_9213.Execute();  break;
			case 9214:  SL_9214.Execute();  break;
			case 9215:  SL_9215.Execute();  break;
			case 9216:  SL_9216.Execute();  break;

			case 9301:  SL_9301.Execute();  break;
			case 9302:  SL_9302.Execute();  break;
			case 9303:  SL_9303.Execute();  break;

			case 9401:  SL_9401.Execute();  break;
			case 9402:  SL_9402.Execute();  break;
			case 9403:  SL_9403.Execute();  break;
			case 9404:  SL_9404.Execute();  break;
			case 9405:  SL_9405.Execute();  break;
			case 9406:  SL_9406.Execute();  break;
			case 9407:  SL_9407.Execute();  break;

			case 9500:  SL_9500.Execute();  break;

			default:  Msg.Display("UNKNOWN ERROR");  break;
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}
