package com.swynex.library.util;

import com.swynex.library.exception.LibraryException;
import com.swynex.library.model.Book;
import com.swynex.library.model.BorrowRecord;
import com.swynex.library.model.Member;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles file-based persistence for books, members, and borrowing records.
 */
public class FileManager {

    private static final String DELIMITER = "|";
    private static final String DEFAULT_DATA_DIR = "data";

    private final Path booksFile;
    private final Path membersFile;
    private final Path borrowRecordsFile;

    public FileManager() {
        this(Paths.get(DEFAULT_DATA_DIR));
    }

    public FileManager(Path dataDirectory) {
        this.booksFile = dataDirectory.resolve("books.txt");
        this.membersFile = dataDirectory.resolve("members.txt");
        this.borrowRecordsFile = dataDirectory.resolve("borrow_records.txt");
    }

    public void saveBooks(List<Book> books) throws LibraryException {
        List<String> lines = new ArrayList<>();
        for (Book book : books) {
            lines.add(String.join(DELIMITER,
                    escape(book.getBookId()),
                    escape(book.getTitle()),
                    escape(book.getAuthor()),
                    escape(book.getCategory()),
                    String.valueOf(book.getTotalCopies()),
                    String.valueOf(book.getAvailableCopies())));
        }
        writeLines(booksFile, lines);
    }

    public List<Book> loadBooks() throws LibraryException {
        List<Book> books = new ArrayList<>();
        for (String line : readLines(booksFile)) {
            List<String> parts = splitEscaped(line);
            if (parts.size() != 6) {
                throw new LibraryException("Corrupted book record in " + booksFile.getFileName() + ": " + line);
            }
            try {
                int totalCopies = Integer.parseInt(parts.get(4));
                int availableCopies = Integer.parseInt(parts.get(5));
                books.add(new Book(parts.get(0), parts.get(1), parts.get(2), parts.get(3),
                        totalCopies, availableCopies));
            } catch (NumberFormatException ex) {
                throw new LibraryException("Invalid copy count in " + booksFile.getFileName() + ": " + line, ex);
            }
        }
        return books;
    }

    public void saveMembers(List<Member> members) throws LibraryException {
        List<String> lines = new ArrayList<>();
        for (Member member : members) {
            String borrowedJoined = String.join(",", member.getBorrowedBookIds());
            lines.add(String.join(DELIMITER,
                    escape(member.getUserId()),
                    escape(member.getName()),
                    escape(member.getEmail()),
                    escape(member.getPhone()),
                    member.getMembershipDate().toString(),
                    escape(borrowedJoined)));
        }
        writeLines(membersFile, lines);
    }

    public List<Member> loadMembers() throws LibraryException {
        List<Member> members = new ArrayList<>();
        for (String line : readLines(membersFile)) {
            List<String> parts = splitEscaped(line);
            if (parts.size() != 6) {
                throw new LibraryException("Corrupted member record in " + membersFile.getFileName() + ": " + line);
            }
            try {
                LocalDate joinedDate = LocalDate.parse(parts.get(4));
                List<String> borrowedIds = parts.get(5).isBlank()
                        ? new ArrayList<>()
                        : Arrays.asList(parts.get(5).split(","));
                members.add(new Member(parts.get(0), parts.get(1), parts.get(2), parts.get(3),
                        joinedDate, borrowedIds));
            } catch (RuntimeException ex) {
                throw new LibraryException("Invalid member data in " + membersFile.getFileName() + ": " + line, ex);
            }
        }
        return members;
    }

    public void saveBorrowRecords(List<BorrowRecord> records) throws LibraryException {
        List<String> lines = new ArrayList<>();
        for (BorrowRecord record : records) {
            String returnDateText = record.getReturnDate() != null ? record.getReturnDate().toString() : "";
            lines.add(String.join(DELIMITER,
                    escape(record.getRecordId()),
                    escape(record.getBookId()),
                    escape(record.getBookTitle()),
                    escape(record.getMemberId()),
                    escape(record.getMemberName()),
                    record.getBorrowDate().toString(),
                    record.getDueDate().toString(),
                    returnDateText,
                    escape(record.getStatus())));
        }
        writeLines(borrowRecordsFile, lines);
    }

    public List<BorrowRecord> loadBorrowRecords() throws LibraryException {
        List<BorrowRecord> records = new ArrayList<>();
        for (String line : readLines(borrowRecordsFile)) {
            List<String> parts = splitEscaped(line);
            if (parts.size() != 9) {
                throw new LibraryException("Corrupted borrow record in "
                        + borrowRecordsFile.getFileName() + ": " + line);
            }
            try {
                LocalDate borrowDate = LocalDate.parse(parts.get(5));
                LocalDate dueDate = LocalDate.parse(parts.get(6));
                LocalDate returnDate = parts.get(7).isBlank() ? null : LocalDate.parse(parts.get(7));
                records.add(new BorrowRecord(
                        parts.get(0), parts.get(1), parts.get(2),
                        parts.get(3), parts.get(4),
                        borrowDate, dueDate, returnDate, parts.get(8)));
            } catch (RuntimeException ex) {
                throw new LibraryException("Invalid borrow record data in "
                        + borrowRecordsFile.getFileName() + ": " + line, ex);
            }
        }
        return records;
    }

    private List<String> readLines(Path filePath) throws LibraryException {
        ensureFileExists(filePath);
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank() && !line.trim().startsWith("#")) {
                    lines.add(line);
                }
            }
        } catch (IOException ex) {
            throw new LibraryException("Failed to read data file: " + filePath, ex);
        }
        return lines;
    }

    private void writeLines(Path filePath, List<String> lines) throws LibraryException {
        ensureFileExists(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new LibraryException("Failed to save data file: " + filePath, ex);
        }
    }

    private void ensureFileExists(Path filePath) throws LibraryException {
        try {
            Path parent = filePath.getParent();
            if (parent != null && Files.notExists(parent)) {
                Files.createDirectories(parent);
            }
            if (Files.notExists(filePath)) {
                Files.createFile(filePath);
            }
        } catch (IOException ex) {
            throw new LibraryException("Could not initialize storage file: " + filePath, ex);
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", "")
                .replace("\n", " ");
    }

    private static List<String> splitEscaped(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (escaping) {
                current.append(ch);
                escaping = false;
            } else if (ch == '\\') {
                escaping = true;
            } else if (ch == '|') {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        if (escaping) {
            current.append('\\');
        }
        tokens.add(current.toString());
        return tokens;
    }
}
