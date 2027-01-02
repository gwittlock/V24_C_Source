

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;
import java.sql.*;
import java.sql.SQLException;
import java.sql.Statement;
public class AdoExample {

  public static void main(java.lang.String[] args) {

    // DCOM authentication: Make sure NT Domain, NT User, NT Password are valid credentials.
    // Uncomment this line if AdoExample.java remotely accesses ADO:
    // com.linar.jintegra.AuthInfo.setDefault("NT Domain", "NT User", "NT Password");

    // Make sure the path to your .mdb file is correct.
    String dsn = "driver=Microsoft Access Driver (*.mdb);dbq=C:\\pure\\products.mdb";

    try {
      // Specify host name or IP address of ADO machine as parameter if
      // AdoExample.java remotely accesses ADO.
      // msado15.Connection c = new msado15.Connection("123.456.789.0");
      msado15.Connection c = new msado15.Connection();

      c.open(dsn, null, null, -1);
      Object[] recordsEffected = { null };
      msado15._Recordset rs = c.execute("SELECT * FROM Products", recordsEffected, -1);

      if (rs==null) {
        System.out.println("Recordset is empty.");
      } else {
        while (!rs.isEOF()) {
          msado15.Fields fields = rs.getFields();
          int fieldCount = fields.getCount();
          for (int i = 0; i < fieldCount; i++) {
            msado15.Field field = fields.getItem(new Integer(i));
            System.out.println(field.getName() + " = " + field.getValue());
          }
          rs.moveNext();
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      // Release all remote objects that haven't already been garbage collected.
      com.linar.jintegra.Cleaner.releaseAll();
    }
  }
}