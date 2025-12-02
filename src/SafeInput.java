import java.util.Scanner;
import java.util.regex.Pattern;

public class SafeInput
{
    public static void prettyHeader(int width, String msg)
    {
        if (width < msg.length() + 2) width = msg.length() + 2;
        int padding = (width - msg.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < width; i++) sb.append('=');
        System.out.println(sb.toString());
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < padding; i++) line.append(' ');
        line.append(msg);
        System.out.println(line.toString());
        System.out.println(sb.toString());
    }

    public static String getRegExString(Scanner input, String prompt, String regex)
    {
        Pattern p = Pattern.compile(regex);
        String resp;
        while (true)
        {
            System.out.print(prompt + ": ");
            resp = input.nextLine().trim();
            if (p.matcher(resp).matches())
                return resp;
            System.out.println("Invalid entry, please try again.");
        }
    }

    public static boolean getYesNoConfirm(Scanner input, String prompt)
    {
        String resp;
        while (true)
        {
            System.out.print(prompt + " (Y/N): ");
            resp = input.nextLine().trim();
            if (resp.equalsIgnoreCase("Y") || resp.equalsIgnoreCase("YES"))
                return true;
            if (resp.equalsIgnoreCase("N") || resp.equalsIgnoreCase("NO"))
                return false;
            System.out.println("Please enter Y or N.");
        }
    }

    public static String getNonZeroLenString(Scanner input, String prompt)
    {
        String resp;
        while (true)
        {
            System.out.print(prompt + ": ");
            resp = input.nextLine();
            if (resp != null && resp.trim().length() > 0)
                return resp;
            System.out.println("Entry must not be empty.");
        }
    }

    public static int getRangedInt(Scanner input, String prompt, int low, int high)
    {
        String resp;
        int val;
        while (true)
        {
            System.out.print(prompt + " [" + low + "-" + high + "]: ");
            resp = input.nextLine().trim();
            try
            {
                val = Integer.parseInt(resp);
                if (val >= low && val <= high)
                    return val;
            }
            catch (NumberFormatException ignored) {}
            System.out.println("Invalid number, try again.");
        }
    }
}
