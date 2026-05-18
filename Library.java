import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Library {

    // <ISBN, BOOK> -> O(1) COMPLEXITY FOR ISBN LOOKUP
    public static Map<String, Book> bookMap = new HashMap<>();
    public static ArrayList<Book> borrowedList = new ArrayList<>();
    public static File currentFile;


    // MAIN
    public static void main(String[] args) {

        Scanner stdin = new Scanner(System.in);
        System.out.print("Please specify the datafile: ");
        String fileName = stdin.nextLine();

        while(!checkFileExists(fileName)) {
            System.out.println("The path " + fileName + " either does not exist or is "
                                + "inaccessible.");
            System.out.print("Please re-specify the datafile: ");
            fileName = stdin.nextLine();
        }

        File bookFile = new File(fileName);
        currentFile = bookFile;
        loadToMap(bookFile);
        File borrowedBookFile = new File("borrowedBooks.txt");
        try {
            borrowedBookFile.createNewFile();
        } catch (IOException e) {
            System.out.println("Could not initialize log file: " + e.getMessage());
        }
        loadBorrowedData(borrowedBookFile);

        System.out.println("Welcome to the Lavoisier Library Management System, please choose "
                            + "an option: ");

        StringBuilder builder = new StringBuilder();
        builder.append("1: List all books in the system\n");
        builder.append("2: Add a book\n");
        builder.append("3: Borrow a book\n");
        builder.append("4: Search for a book\n");
        builder.append("5: Save books to file\n");
        builder.append("6: Load books from file\n");
        builder.append("7. Return a book\n");

        System.out.println(builder);
        String input = stdin.nextLine();

        while (!input.isEmpty()) {
            switch(input.charAt(0)) {
                case '1':  // list books
                    System.out.println("\n--- Library Inventory Summary ---");
                    System.out.println("Total unique books registered: " + bookMap.size());
                    System.out.println("---------------------------------");
                    
                    if (bookMap.isEmpty()) {
                        System.out.println("The library inventory is currently empty.");
                    } else {
                        System.out.println("Previewing first 5 catalog entries:");
                        bookMap.entrySet().stream().limit(5)
                            .forEach(entry -> System.out.println(entry.getKey() + " | " +
                                     entry.getValue()));
                        
                        if (bookMap.size() > 5) {
                            System.out.printf("... and there are %d more books available in the "
                                                + "database.\n", (bookMap.size() - 5));
                        }
                    }
                    System.out.println("---------------------------------\n");
                    break;

                case '2':  // add books
                    System.out.println("What is the book name?");
                    String title = stdin.nextLine().trim();

                    System.out.println("Who is the author? Ideally, type using this format:"
                                       + "\nlastName, firstName");
                    String authorName = stdin.nextLine().trim();

                    System.out.println("What is the ISBN of the book?");
                    String isbn = stdin.nextLine().trim().toUpperCase();

                    System.out.println("Lastly, what is the publication year?");
                    String publicationYear = stdin.nextLine().trim();

                    addBook(new Book(title, authorName, isbn, publicationYear));
                    break;

                case '3':  // borrow books
                    if (bookMap.isEmpty()) {
                        System.out.println("The library inventory is currently empty.");
                        break;
                    }

                    // hash values go into indexed list
                    List<Book> borrowIndexList = new ArrayList<>(bookMap.values());
                    
                    System.out.println("\n--- Available Books ---");
                    for (int i = 0; i < borrowIndexList.size(); i++) {
                        Book b = borrowIndexList.get(i);
                        String status = b.isAvailable() ? "Available" : "Checked Out";
                        System.out.printf("[%d] %s by %s (%s)\n", (i + 1), b.getTitle(), b.getAuthor(), status);
                    }

                    System.out.printf("Choose a book to borrow [1-%d]: ", borrowIndexList.size());
                    try {
                        int choiceIndex = Integer.parseInt(stdin.nextLine().trim()) - 1;
                        if (choiceIndex >= 0 && choiceIndex < borrowIndexList.size()) {
                            Book selectedBook = borrowIndexList.get(choiceIndex);
                            // get book's isbn string
                            borrowBook(borrowedBookFile, selectedBook.getIsbn());
                        } else {
                            System.out.println("Invalid selection. Choice out of bounds.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: You must only enter a valid integer number.");
                    }
                    break;

                case '4':  //search for books
                    System.out.println("\nSearch Menu:");
                    System.out.println("  A. Search by ISBN Key");
                    System.out.println("  B. Search by Title (Partial Match)");
                    System.out.println("  C. Search by Author (Partial Match)");
                    System.out.print("Make selection (A-C): ");
                    String searchChoice = stdin.nextLine().trim().toUpperCase();
                    
                    System.out.print("Enter your search query details: ");
                    String query = stdin.nextLine();

                    if (searchChoice.equals("A")) {
                        Book result = searchByIsbn(query);
                        if (result != null) System.out.println("\n[Record Found]\n" + result + "\n");
                        else System.out.println("No matching ISBN records located.");
                    } else if (searchChoice.equals("B")) {
                        List<Book> matches = searchByTitle(query);
                        if (!matches.isEmpty()) matches.forEach(System.out::println);
                        else System.out.println("No matching titles found.");
                    } else if (searchChoice.equals("C")) {
                        List<Book> matches = searchByAuthor(query);
                        if (!matches.isEmpty()) matches.forEach(System.out::println);
                        else System.out.println("No matching authors found.");
                    } else {
                        System.out.println("Please input either 'A', 'B', or 'C'.");
                    }
                    break;

                case '5':  // save books to file
                    System.out.print("Enter filename to save to: ");
                    String saveFile = stdin.nextLine().trim();
                    if (!saveFile.isEmpty()) {
                        saveToFile(saveFile);
                    } else {
                        System.out.println("Error: Provide a filename.");
                    }
                    break;

                case '6':  // load books from file
                    System.out.print("Enter filename to load from: ");
                    String loadFile = stdin.nextLine().trim();
                    if (checkFileExists(loadFile)) {
                        currentFile = new File(loadFile);
                        loadToMap(currentFile);
                    } else {
                        System.out.println("Load failed: File does not exist or is unreadable.");
                    }
                    break;

                case '7':  // return
                    System.out.print("Enter the title, ISBN, or author of the book to return: ");
                    String returnQuery = stdin.nextLine().trim().toUpperCase();

                    if (returnQuery.isEmpty()) {
                        System.out.println("Input cannot be empty.");
                        break;
                    }

                    Book bookToReturn = null;

                    // does input match isbn?
                    if (bookMap.containsKey(returnQuery)) {
                        bookToReturn = bookMap.get(returnQuery);
                    } else {
                        // if not, scan values linearly to find a matching title or author
                        for (Book b : bookMap.values()) {
                            if (b.getTitle().toUpperCase().contains(returnQuery) || 
                                b.getAuthor().toUpperCase().contains(returnQuery)) {
                                bookToReturn = b;
                                break;
                            }
                        }
                    }

                    if (bookToReturn != null) {
                        if (returnBook(bookToReturn.getIsbn())) {
                            System.out.printf("Success! '%s' has been safely returned to the shelves.\n", bookToReturn.getTitle());
                        } else {
                            System.out.printf("Transaction failed: '%s' is already marked as available.\n", bookToReturn.getTitle());
                        }
                    } else {
                        System.out.println("No library records found matching your query details.");
                    }
                    break;

                default:
                    System.out.println("Unknown option, please enter a number from 1 to 7.");
            }
            System.out.println(builder);
            System.out.print("Make your selection now (ENTER to quit)>");
            input = stdin.nextLine();
        }

        // autosave to active file
        System.out.println("\nShutting down engine structures. Saving data...");
        saveToFile(currentFile.getName());

        System.out.println("Thank you for using the Lavoisier Library Management System. Bye!");
        stdin.close();
    }


    // O(1) TIME COMPLEXITY, AVOIDS FILENOTFOUNDEXCEPTION
    private static boolean checkFileExists(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }
        File file = new File(path);
        return file.exists() && file.isFile();
    }


    // O(1) INSERTION
    public static void addBook(Book book) {
        bookMap.put(book.getIsbn(), book);
        System.out.println("Book " + book.getTitle() + " successfully added.");
    }


    // O(1) REMOVAL
    public static boolean removeBook(String isbn) {
        if (bookMap.containsKey(isbn)) {
            bookMap.remove(isbn);
            return true;
        }
        return false;
    }


    // O(1) SEARCH - ISBN
    public static Book searchByIsbn(String isbn) {
        // removes accidental spaces, returns null if book not found
        // some isbn numbers have a check digit letter x = 10, so normalize to uppercase
        if (isbn == null) {
            return null;
        }
        return bookMap.get(isbn.trim().toUpperCase());
    }


    // O(n) SEARCH - TITLE
    public static List<Book> searchByTitle(String title) {
        List<Book> titleResults = new ArrayList<>();

        String search = title.toUpperCase().trim();  // not case sensitive
        for (Book book : bookMap.values()) {
            if (book.getTitle().toUpperCase().contains(search)) {
                titleResults.add(book);
            }
        }
        return titleResults;  // will return empty list if no title matches
    }


    // O(n) SEARCH - AUTHOR
    public static List<Book> searchByAuthor(String author) {
        List<Book> authorResults = new ArrayList<>();
        String search = author.toUpperCase().trim();
        for (Book book : bookMap.values()) {
            if (book.getAuthor().toUpperCase().contains(search)) {
                authorResults.add(book);
            }
        }
        return authorResults;  // will return empty list if no author matches
    }


    // O(1) BORROWING
    public static boolean borrowBook(File file, String isbn) {
        // retrieve by isbn (null if not found), remove accidental spaces
        if (isbn == null) {
            return false;
        }
        Book book = bookMap.get(isbn.trim().toUpperCase());

        // verify existence and availability of book
        if ((book != null) && (book.isAvailable())) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(book.getTitle() + ", " + book.getAuthor() + ", " + book.getIsbn() + ", "
                         + book.getPublicYear());
                bw.newLine();

                book.setAvailable(false);
                if (!borrowedList.contains(book)) {
                    borrowedList.add(book);
                }

                System.out.println("You are now borrowing " + book.getTitle() + " by "
                                   + book.getAuthor());
                return true;

            } catch (IOException e) {
                System.out.println(e.getMessage());
                return false;
            }
        }

        System.out.println("Book is currently unavailable or does not exist.");
        return false;  // book does not exist or has been borrowed
    }


    // O(1) RETURNING
    public static boolean returnBook(String isbn) {
        // empty isbn is not a book
        if (isbn == null) {
            return false;
        }

        // note: book must already exist in the library (otherwise, not a return)
        Book book = bookMap.get(isbn.trim().toUpperCase());

        // verify existence and availability of book
        if ((book != null) && (!book.isAvailable())) {
            book.setAvailable(true);
            return true;
        }
        return false;  // book does not exist or was not borrowed
    }


    // TIME COMPLEXITY O(1), SPACE COMPLEXITY O(n)
    private static void loadToMap(File file) {
        try (Scanner fileReader = new Scanner(file)) {
            bookMap.clear();
            int lineCounter = 0;

            while (fileReader.hasNext()) {
                lineCounter++;
                String line = fileReader.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] pointer = line.split("\\s*,\\s*");
                if (pointer.length >= 4) {
                    // title, year, and isbn remain unchanged
                    String title = pointer[0].trim();
                    String year = pointer[pointer.length - 1].trim();
                    String isbn = pointer[pointer.length - 2].trim().toUpperCase();

                    // authors' names range from 1 to 4
                    StringBuilder builder = new StringBuilder();
                    for (int x = 1; x < pointer.length - 2; x++) {
                        if (builder.length() > 0) {
                            builder.append(", ");
                        }
                        builder.append(pointer[x].trim());
                    }
                    String author = builder.toString();
                    bookMap.put(isbn, new Book(title, author, isbn, year));
                } else {
                    System.out.printf("Skipping line #%d, bad format.\n", lineCounter);
                }
            }

            System.out.println("Books successfully loaded from " + file.getName());
            System.out.println("Total books loaded: " + bookMap.size());
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }


    // SAME AS LOADTOMAP, BUT LOADS TO BORROWEDLIST INSTEAD
    private static void loadBorrowedData(File file) {
        try (Scanner fileReader = new Scanner(file)) {
            while (fileReader.hasNext()) {
                String line = fileReader.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] pointer = line.split("\\s*,\\s*");
                if (pointer.length >= 4) {
                    // get normalized isbn
                    String isbn = pointer[pointer.length - 2].trim().toUpperCase();
                    
                    // lookup matching book with isbn
                    Book bookInSystem = bookMap.get(isbn);
                    if (bookInSystem != null) {
                        bookInSystem.setAvailable(false);
                        if (!borrowedList.contains(bookInSystem)) {
                            borrowedList.add(bookInSystem);
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
        }
    }


    // TIME COMPLEXITY: O(n), SAVES ALL BOOKS IN MAP TO FILE
    public static void saveToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {

            for (Book book : bookMap.values()) {
                writer.write(book.getTitle() + ", " + book.getAuthor() + ", " + 
                             book.getIsbn() + ", " + book.getPublicYear());
                writer.newLine();
            }

            System.out.println("Books successfully saved to database file: " + filename);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

}