package com.example.bai3.controller;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.bai3.dao.FoodRepository;
import com.example.bai3.model.Food;

@Controller
public class FoodController {

    private static final List<String> CATEGORIES = Arrays.asList("Khai vị", "Món chính", "Đồ uống", "Tráng miệng");
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png");
    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";

    @ModelAttribute("categories")
    public List<String> populateCategories() {
        return CATEGORIES;
    }

    @GetMapping("/food/add")
    public String showAddForm(Model model) {
        return "food-add";
    }

    @PostMapping("/food/add")
    public String addFood(@RequestParam("name") String name,
                          @RequestParam("category") String category,
                          @RequestParam("price") double price,
                          @RequestParam("image") MultipartFile image,
                          Model model) {

        if (image.isEmpty()) {
            model.addAttribute("error", "Bạn chưa đính kèm hình ảnh!");
            return "food-add";
        }

        String filename = image.getOriginalFilename();
        String ext = filename.substring(filename.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            model.addAttribute("error", "Chỉ chấp nhận file ảnh (.jpg, .jpeg, .png)");
            return "food-add";
        }

        if (price < 0) {
            model.addAttribute("error", "Giá món ăn phải >= 0");
            return "food-add";
        }

        String savePath = UPLOAD_DIR + filename;
        try {
            image.transferTo(new File(savePath));
        } catch (IOException e) {
            e.printStackTrace();
            model.addAttribute("error", "Lỗi khi lưu file");
            return "food-add";
        }

        Food food = new Food(name, category, price, savePath);
        FoodRepository.foods.add(food);

        System.out.println("Món vừa thêm: " + food);
        System.out.println("Tổng số món hiện có: " + FoodRepository.foods.size());

        model.addAttribute("success", "Đã thêm món ăn thành công!");
        return "food-add";
    }
}