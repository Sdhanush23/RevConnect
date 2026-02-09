package com.revconnect.ui;

import com.revconnect.model.Post;
import com.revconnect.model.Product;
import com.revconnect.model.User;
import com.revconnect.service.AnalyticsService;
import com.revconnect.service.PostService;
import com.revconnect.service.ProductService;
import com.revconnect.model.BusinessLink;
import com.revconnect.service.BusinessLinkService;


import java.util.List;
import java.util.Scanner;

public class BusinessDashboard extends PersonalDashboard {

    @Override
    protected void showExtraOptions(int startNumber) {
        System.out.println(startNumber + ". Create Promotional Post 🚀");
        System.out.println((startNumber + 1) + ". View Business Analytics 📊");
        System.out.println((startNumber + 2) + ". Create Product 🛍");
        System.out.println((startNumber + 3) + ". View My Products 📦");
        System.out.println((startNumber + 4) + ". Edit Product ✏️");
        System.out.println((startNumber + 5) + ". Delete Product 🗑");
        System.out.println((startNumber + 6) + ". Add Business Link 🔗");
        System.out.println((startNumber + 7) + ". View My Links 🌐");
        System.out.println((startNumber + 8) + ". Delete Link ❌");
    }



    protected int getExtraOptionCount() {
        return 9;
    }


    @Override
    protected boolean handleExtraOption(int choice, User user, Scanner sc) {

        switch (choice) {
            case 33: {
                System.out.println("\n--- Create Promotional Post ---");

                System.out.print("Enter post content: ");
                String content = sc.nextLine();

                if (content == null || content.trim().isEmpty()) {
                    System.out.println("Post content cannot be empty ❌");
                    return true;
                }

                System.out.print("Enter Call-To-Action (e.g. Learn More / Shop Now): ");
                String cta = sc.nextLine();

                Post post = new Post();
                post.setUserId(user.getUserId());
                post.setContent(content);
                post.setPromotional(true);
                post.setCtaText(cta);

                ProductService productService = new ProductService();
                List<Product> products = productService.getProductsByBusiness(user.getUserId());

                if (products.isEmpty()) {
                    System.out.println("No products found. Please create product first ❌");
                    return true;
                }

                System.out.println("\nAvailable Products:");
                for (Product p : products) {
                    System.out.println(p.getProductId() + " - " + p.getProductName());
                }

                System.out.print("Enter Product ID to tag (or 0 to skip): ");
                int selectedId = Integer.parseInt(sc.nextLine());

                if (selectedId != 0) {
                    post.setProductId(selectedId);   // ✅ THIS IS WHERE IT GOES
                }

                System.out.print("Schedule this promotional post? (yes/no): ");
                String scheduleChoice = sc.nextLine().trim().toLowerCase();


                if (scheduleChoice.equals("yes")) {

                    System.out.print("Enter scheduled time (yyyy-MM-dd HH:mm): ");
                    String timeInput = sc.nextLine();

                    try {
                        java.sql.Timestamp scheduledTime =
                                java.sql.Timestamp.valueOf(timeInput + ":00");

                        post.setScheduled(true);
                        post.setScheduledTime(scheduledTime);

                    } catch (Exception e) {
                        System.out.println("Invalid date format ❌");
                        return true;
                    }
                }

                PostService postService = new PostService();
                boolean created = postService.createPromotionalPost(post);

                if (created)
                    System.out.println("Promotional post created successfully 🚀");
                else
                    System.out.println("Failed to create promotional post ❌");

                return true;
            }
            case 34: {
                AnalyticsService analyticsService = new AnalyticsService();
                analyticsService.showAnalytics(user.getUserId());
                return true;
            }
            case 35: {
                System.out.println("\n--- Create Product ---");

                System.out.print("Enter Product Name: ");
                String productName = sc.nextLine();

                if (productName == null || productName.trim().isEmpty()) {
                    System.out.println("Product name cannot be empty ❌");
                    return true;
                }

                System.out.print("Enter Description: ");
                String desc = sc.nextLine();

                double price = 0;
                while (true) {
                    try {
                        System.out.print("Enter Price: ");
                        price = Double.parseDouble(sc.nextLine());

                        if (price < 0) {
                            System.out.println("Price cannot be negative ❌");
                            continue;
                        }

                        break;

                    } catch (NumberFormatException e) {
                        System.out.println("Invalid price! Please enter a valid number ❌");
                    }
                }

                int stock = 0;
                while (true) {
                    try {
                        System.out.print("Enter Stock: ");
                        stock = Integer.parseInt(sc.nextLine());

                        if (stock < 0) {
                            System.out.println("Stock cannot be negative ❌");
                            continue;
                        }

                        break;

                    } catch (NumberFormatException e) {
                        System.out.println("Invalid stock! Please enter a whole number ❌");
                    }
                }


                Product newProduct = new Product();
                newProduct.setBusinessId(user.getUserId());
                newProduct.setProductName(productName);
                newProduct.setDescription(desc);
                newProduct.setPrice(price);
                newProduct.setStock(stock);

                ProductService productService = new ProductService();
                boolean createdProduct = productService.createProduct(newProduct);

                if (createdProduct)
                    System.out.println("Product created successfully ✅");
                else
                    System.out.println("Failed to create product ❌");

                return true;

            }
            case 36: {
                ProductService psService = new ProductService();
                List<Product> products = psService.getProductsByBusiness(user.getUserId());

                System.out.println("\n--- My Products ---");

                if (products.isEmpty()) {
                    System.out.println("No products found ❌");
                } else {
                    for (Product p : products) {
                        System.out.println("ID: " + p.getProductId() +
                                " | Name: " + p.getProductName());
                    }
                }

                return true;
            }
            case 37: {

                ProductService productService = new ProductService();
                List<Product> products = productService.getProductsByBusiness(user.getUserId());

                if (products.isEmpty()) {
                    System.out.println("No products available to edit ❌");
                    return true;
                }

                System.out.println("\n--- Edit Product ---");
                for (Product p : products) {
                    System.out.println(p.getProductId() + " - " + p.getProductName());
                }

                System.out.print("Enter Product ID to edit: ");
                int productId = Integer.parseInt(sc.nextLine());

                Product selected = null;
                for (Product p : products) {
                    if (p.getProductId() == productId) {
                        selected = p;
                        break;
                    }
                }

                selected.setBusinessId(user.getUserId());

                if (selected == null) {
                    System.out.println("Invalid Product ID ❌");
                    return true;
                }

                System.out.print("Enter New Name: ");
                selected.setProductName(sc.nextLine());

                System.out.print("Enter New Description: ");
                selected.setDescription(sc.nextLine());

                System.out.print("Enter New Price: ");
                selected.setPrice(Double.parseDouble(sc.nextLine()));

                System.out.print("Enter New Stock: ");
                selected.setStock(Integer.parseInt(sc.nextLine()));

                boolean updated = productService.updateProduct(selected);

                if (updated)
                    System.out.println("Product updated successfully ✅");
                else
                    System.out.println("Failed to update product ❌");

                return true;
            }
            case 38: {

                ProductService productService = new ProductService();
                List<Product> products = productService.getProductsByBusiness(user.getUserId());

                if (products.isEmpty()) {
                    System.out.println("No products available to delete ❌");
                    return true;
                }

                System.out.println("\n--- Delete Product ---");
                for (Product p : products) {
                    System.out.println(p.getProductId() + " - " + p.getProductName());
                }

                System.out.print("Enter Product ID to delete: ");
                int productId = Integer.parseInt(sc.nextLine());

                boolean used = productService.isProductUsed(productId);

                if (used) {
                    System.out.println("Cannot delete! Product is used in promotional posts ❌");
                    return true;
                }

                boolean deleted = productService.deleteProduct(productId, user.getUserId());

                if (deleted)
                    System.out.println("Product deleted successfully ✅");
                else
                    System.out.println("Failed to delete product ❌");

                return true;
            }

            case 39: {

                System.out.println("\n--- Add Business Link ---");

                System.out.print("Enter Link Title: ");
                String title = sc.nextLine();

                if (title == null || title.trim().isEmpty()) {
                    System.out.println("Link title cannot be empty ❌");
                    return true;
                }

                System.out.print("Enter Link URL: ");
                String url = sc.nextLine();

                if (url == null || url.trim().isEmpty()) {
                    System.out.println("Link URL cannot be empty ❌");
                    return true;
                }

                BusinessLink link = new BusinessLink();
                link.setBusinessId(user.getUserId());
                link.setLinkTitle(title);
                link.setLinkUrl(url);

                BusinessLinkService linkService = new BusinessLinkService();
                boolean added = linkService.addLink(link);

                if (added)
                    System.out.println("Business link added successfully ✅");
                else
                    System.out.println("Failed to add link ❌");

                return true;
            }

            case 40: {

                BusinessLinkService linkService = new BusinessLinkService();
                List<BusinessLink> links = linkService.getLinksByBusiness(user.getUserId());

                System.out.println("\n--- My Business Links ---");

                if (links.isEmpty()) {
                    System.out.println("No links found ❌");
                } else {
                    for (BusinessLink link : links) {
                        System.out.println("ID: " + link.getLinkId());
                        System.out.println("Title: " + link.getLinkTitle());
                        System.out.println("URL: " + link.getLinkUrl());
                        System.out.println("-----------------------------------");
                    }
                }

                return true;
            }

            case 41: {

                BusinessLinkService linkService = new BusinessLinkService();
                List<BusinessLink> links = linkService.getLinksByBusiness(user.getUserId());

                if (links.isEmpty()) {
                    System.out.println("No links available to delete ❌");
                    return true;
                }

                System.out.println("\n--- Delete Business Link ---");
                for (BusinessLink link : links) {
                    System.out.println(link.getLinkId() + " - " + link.getLinkTitle());
                }

                System.out.print("Enter Link ID to delete: ");
                int linkId = Integer.parseInt(sc.nextLine());

                boolean deleted = linkService.deleteLink(linkId, user.getUserId());

                if (deleted)
                    System.out.println("Link deleted successfully ✅");
                else
                    System.out.println("Failed to delete link ❌");

                return true;
            }


            default:
                return false;
        }
    }
}







