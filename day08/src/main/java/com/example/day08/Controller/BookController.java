package com.example.day08.Controller;

import com.example.day08.Service.AuthorService;
import com.example.day08.Service.BookService;
import com.example.day08.entity.Author;
import com.example.day08.entity.Book;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;
    @Autowired
    private AuthorService authorService;

    // Đường dẫn lưu file
    private static final String UPLOAD_DIR = "src/main/resources/static/";
    private static final String UPLOAD_PathFile = "images/products/";

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "books/book-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorService.getAllAuthors());
        return "books/book-form";
    }

    @PostMapping("/new")
    public String saveBook(@ModelAttribute Book book,
                           // Sửa lỗi 400: Đặt required = false để cho phép không chọn tác giả
                           @RequestParam(value = "authorIds", required = false) List<Long> authorIds,
                           @RequestParam("imageBook") MultipartFile imageFile) {

        // 1. Logic giữ lại ảnh cũ khi EDIT và không up ảnh mới
        if (imageFile.isEmpty()) {
            if (book.getId() != null) {
                Book oldBook = bookService.getBookById(book.getId());
                if (oldBook != null) {
                    book.setImgUrl(oldBook.getImgUrl());
                }
            }
        } else {
            // 2. Logic lưu ảnh mới
            try {
                String originalFilename = StringUtils.cleanPath(imageFile.getOriginalFilename());
                String fileExtension = "";
                int i = originalFilename.lastIndexOf('.');
                if (i > 0) {
                    fileExtension = originalFilename.substring(i);
                }

                String newFileName = book.getCode() + fileExtension;
                Path uploadPath = Paths.get(UPLOAD_DIR + UPLOAD_PathFile);

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                Path filePath = uploadPath.resolve(newFileName);
                // Dùng REPLACE_EXISTING để ghi đè file ảnh
                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                book.setImgUrl("/" + UPLOAD_PathFile + newFileName);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // 3. Xử lý danh sách tác giả
        if (authorIds != null && !authorIds.isEmpty()) {
            List<Author> authors = new ArrayList<>(authorService.findAllById(authorIds));
            book.setAuthors(authors);
        } else {
            // Quan trọng: Nếu không chọn tác giả, gán list rỗng thay vì null
            book.setAuthors(new ArrayList<>());
        }

        bookService.saveBook(book);
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id);
        model.addAttribute("book", book);
        model.addAttribute("authors", authorService.getAllAuthors());
        return "books/book-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return "redirect:/books";
    }
}