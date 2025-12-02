import javax.swing.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class FileListMaker
{
    private static ArrayList<String> userList = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        Scanner input = new Scanner(System.in);
        String menuSelection;
        Path currentFile = null;
        boolean isDone = false;
        boolean needsToBeSaved = false;

        do
        {
            boolean saveConfirmation = true;
            printList();
            System.out.print("\n");
            SafeInput.prettyHeader(80, "A-Add D-Delete I-Insert M-Move V-View O-Open S-Save C-Clear Q-Quit");
            menuSelection = SafeInput.getRegExString(input, "Please pick a menu option", "[AaDdIiVvQqMmSsOoCc]");
            menuSelection = menuSelection.toUpperCase();
            System.out.print("\n");

            if (!userList.isEmpty())
            {
                switch (menuSelection)
                {
                    case "A":
                        addToList(input);
                        needsToBeSaved = true;
                        break;
                    case "D":
                        deleteFromList(input);
                        needsToBeSaved = true;
                        break;
                    case "I":
                        insertIntoList(input);
                        needsToBeSaved = true;
                        break;
                    case "M":
                        moveOnList(input);
                        needsToBeSaved = true;
                        break;
                    case "V":
                        menuPrint();
                        break;
                    case "O":
                        // If there are unsaved changes, require saving (or cancel) before opening another file.
                        if (!needsToBeSaved)
                        {
                            currentFile = openList();
                            if (currentFile != null) needsToBeSaved = false;
                        }
                        else
                        {
                            boolean saveNow = SafeInput.getYesNoConfirm(input, "You have unsaved changes. Save now before opening another file?");
                            if (saveNow)
                            {
                                currentFile = saveList(input, currentFile);
                                needsToBeSaved = false;
                                // After saving, allow opening a file
                                currentFile = openList();
                                if (currentFile != null) needsToBeSaved = false;
                            }
                            else
                            {
                                System.out.println("\nLoad cancelled. Please save your changes before opening another file.\n");
                            }
                        }
                        break;
                    case "S":
                        currentFile = saveList(input, currentFile);
                        needsToBeSaved = false;
                        break;
                    case "C":
                        if (!needsToBeSaved)
                        {
                            userList.clear();
                        }
                        else
                        {
                            saveConfirmation = SafeInput.getYesNoConfirm(input, "Would you like to save the file?");
                            if (saveConfirmation)
                            {
                                System.out.print("\nPlease save the file from the menu.\n");
                                break;
                            }
                            else
                            {
                                userList.clear();
                            }
                        }
                        break;
                    case "Q":
                        if (!needsToBeSaved)
                        {
                            isDone = quitList(input);
                        }
                        else
                        {
                            saveConfirmation = SafeInput.getYesNoConfirm(input, "Would you like to save the file?");
                            if (saveConfirmation)
                            {
                                System.out.print("\nPlease save the file from the menu.\n");
                                break;
                            }
                            else
                            {
                                isDone = quitList(input);
                            }
                        }
                        break;
                }
            }
            else
            {
                switch (menuSelection) {
                    case "A":
                        addToList(input);
                        needsToBeSaved = true;
                        break;
                    case "D":
                    case "I":
                    case "M":
                    case "V":
                    case "C":
                        System.out.println("The list is empty, please select Add to start list.\n");
                        break;
                    case "O":
                        // Even when list is empty, respect unsaved-state (defensive). If none, open normally.
                        if (!needsToBeSaved)
                        {
                            currentFile = openList();
                            if (currentFile != null) needsToBeSaved = false;
                        }
                        else
                        {
                            boolean saveNow = SafeInput.getYesNoConfirm(input, "You have unsaved changes. Save now before opening another file?");
                            if (saveNow)
                            {
                                currentFile = saveList(input, currentFile);
                                needsToBeSaved = false;
                                currentFile = openList();
                                if (currentFile != null) needsToBeSaved = false;
                            }
                            else
                            {
                                System.out.println("\nLoad cancelled. Please save your changes before opening another file.\n");
                            }
                        }
                        break;
                    case "S":
                        currentFile = saveList(input, currentFile);
                        needsToBeSaved = false;
                        break;
                    case "Q":
                        isDone = quitList(input);
                        break;
                }
            }
        }
        while (!isDone);
    }

    private static void addToList(Scanner input)
    {
        String userAdd = SafeInput.getNonZeroLenString(input,"Please enter the data you would like to add");
        userList.add(userAdd);
        System.out.print("\nThe data has been added.\n\n");
    }

    private static void deleteFromList(Scanner input)
    {
        int userDelete = SafeInput.getRangedInt(input,"Please enter the index number of the item you want to delete",1,userList.size());
        userList.remove(userDelete - 1);
        System.out.print("\nThe data has been removed.\n\n");
    }

    private static void insertIntoList(Scanner input)
    {
        String userInsert = SafeInput.getNonZeroLenString(input,"Please enter the data you would like to insert");
        // allow inserting at end as well
        int userInsertIndex = SafeInput.getRangedInt(input,"Please enter the index you would like to add at", 1, userList.size() + 1);
        userList.add(userInsertIndex - 1, userInsert);
        System.out.print("\nThe data has been added.\n\n");
    }

    private static void moveOnList(Scanner input)
    {
        int originalIndex = SafeInput.getRangedInt(input,"Please enter the data you would like to move", 1, userList.size());
        String userMove = userList.get(originalIndex - 1);
        int moveToIndex = SafeInput.getRangedInt(input,"Please enter the index you would like to move to", 1, userList.size());

        // remove original and insert at adjusted destination
        userList.remove(originalIndex - 1);
        int destIndex = moveToIndex - 1;
        if (originalIndex - 1 < destIndex) destIndex--; // adjust because list shifted left after removal
        userList.add(destIndex, userMove);

        System.out.print("\nThe data has been moved.\n\n");
    }

    private static void printList()
    {
        if(!userList.isEmpty())
        {
            for (int x = 0; x < userList.size(); x++)
            {
                System.out.println((x + 1) + ": " + userList.get(x));
            }
        }
        else
        {
            System.out.println("List is empty.");
        }
    }

    private static void menuPrint()
    {
        if(!userList.isEmpty())
        {
            for (String s : userList) System.out.println(s);
            System.out.print("\n\n\n");
        }
        else
        {
            System.out.println("List is empty.");
        }
    }

    private static boolean quitList(Scanner input)
    {
        return SafeInput.getYesNoConfirm(input, "Are you sure you want to quit?");
    }

    private static Path saveList(Scanner input, Path currentFile) throws IOException {
        if (currentFile == null)
        {
            String name = SafeInput.getRegExString(input,"Please enter a name for the file", "^[a-zA-Z0-9]+");
            File workingDirectory = new File(System.getProperty("user.dir"));
            currentFile = Paths.get(workingDirectory.getPath(), "src", name + ".txt");
        }

        saveFile(currentFile);
        // reload saved file to confirm
        loadFromPath(currentFile);
        System.out.println("Reloaded saved file to confirm changes:");
        printList();
        return currentFile;
    }

    public static void saveFile(Path file) {
        try
        {
            // overwrite existing file or create new
            Files.write(file, userList, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("Data File Written Successfully: " + file.toString());
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public static Path openList()
    {
        Path result = null;
        try {
            JFileChooser chooser = new JFileChooser();
            File workingDirectory = new File(System.getProperty("user.dir"));
            File subFolder = new File(workingDirectory, "src");
            chooser.setCurrentDirectory(subFolder);

            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION)
            {
                File selectedFile = chooser.getSelectedFile();
                result = selectedFile.toPath();
                loadFromPath(result);
                System.out.println("Loaded file: " + result.toString());
                printList();
            }
            else
            {
                System.out.println("No file chosen.");
            }
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
        return result;
    }

    private static void loadFromPath(Path file) throws IOException
    {
        userList.clear();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        userList.addAll(lines);
    }
}
