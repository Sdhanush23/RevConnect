package com.revconnect.ui;

import com.revconnect.model.*;
import com.revconnect.service.*;
import java.util.*;
import com.revconnect.service.BusinessLinkService;
import com.revconnect.model.BusinessLink;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;


public class PersonalDashboard implements Dashboard {

    private PostService postService = new PostService();
    private LikeService likeService = new LikeService();
    private CommentService commentService = new CommentService();
    private FollowService followService = new FollowService();
    private ConnectionService connectionService = new ConnectionService();
    private NotificationService notificationService = new NotificationService();
    private UserService userService = new UserService();
    private ProfileService profileService = new ProfileService();


    protected int readInt(Scanner sc, String message) {

        while (true) {
            System.out.print(message);

            if (sc.hasNextInt()) {
                int value = sc.nextInt();
                sc.nextLine(); // consume newline
                return value;
            } else {
                System.out.println("Invalid input. Please enter a number. ❌");
                sc.nextLine();
            }
        }
    }

    @Override
    public void start(User user, Scanner sc){

        boolean loggedIn = true;

        while (loggedIn) {

            System.out.println("\n--- Dashboard ---");
            System.out.println("1. Create Post");
            System.out.println("2. View My Posts");
            System.out.println("3. View Feed");
            System.out.println("4. Filter Feed By User Type 🔍");
            System.out.println("5. Like Post");
            System.out.println("6. Unlike Post");
            System.out.println("7. Edit Post");
            System.out.println("8. Delete Post");
            System.out.println("9. Add Comments");
            System.out.println("10. View Comments");
            System.out.println("11. Delete Comment");
            System.out.println("12. Follow User");
            System.out.println("13. Unfollow User");
            System.out.println("14. View Following");
            System.out.println("15. View Followers");
            System.out.println("16. View My Profile");
            System.out.println("17. Edit My Profile");
            System.out.println("18. Search Users");
            System.out.println("19. View User Profile");
            System.out.println("20. Search Posts by Hashtag");
            System.out.println("21. Share/Re-Post Post 🔁");
            System.out.println("22. View Trending Hashtags");
            System.out.println("23. Send Connection Request");
            System.out.println("24. View Pending Request");
            System.out.println("25. Accept Connection Request");
            System.out.println("26. Reject Connection Request");
            System.out.println("27. View My Connections");
            System.out.println("28. Remove Connection");
            System.out.println("29. Change Password");
            int optionNumber = 30;

            if (user.getUserType().equalsIgnoreCase("PERSONAL")) {
                System.out.println(optionNumber++ + ". Toggle Privacy (Public / Private)");
            }

            System.out.println(optionNumber++ + ". View Notifications");
            System.out.println(optionNumber++ + ". Pin Post 📌");
            System.out.println(optionNumber++ + ". Unpin Post ❌");

            showExtraOptions(optionNumber);

            System.out.println((optionNumber + getExtraOptionCount()) + ". Logout");



            int postChoice = readInt(sc, "Enter choice: ");

            int logoutOption = optionNumber + getExtraOptionCount();

            if (postChoice == logoutOption) {
                loggedIn = false;
                System.out.println("Logged out successfully 👋");
                continue;
            }


            if (handleExtraOption(postChoice, user, sc)) {
                continue;
            }

            switch (postChoice) {

                case 1: {

                    System.out.println("\n--- Create Post ---");

                    System.out.print("Enter post content: ");
                    String content = sc.nextLine();

                    Post post = new Post();
                    post.setUserId(user.getUserId());
                    post.setContent(content);

                    // Only Creator & Business can schedule
                    if (user.getUserType().equalsIgnoreCase("CREATOR") ||
                            user.getUserType().equalsIgnoreCase("BUSINESS")) {

                        System.out.print("Schedule this post? (yes/no): ");
                        String scheduleChoice = sc.nextLine().trim().toLowerCase();

                        if (scheduleChoice.equals("yes")) {

                            System.out.print("Enter scheduled time (yyyy-MM-dd HH:mm): ");
                            String timeInput = sc.nextLine();

                            try {

                                LocalDateTime dateTime =
                                        LocalDateTime.parse(timeInput,
                                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

                                if (dateTime.isBefore(LocalDateTime.now())) {
                                    System.out.println("Scheduled time must be in the future ❌");
                                    break;
                                }

                                post.setScheduled(true);
                                post.setScheduledTime(Timestamp.valueOf(dateTime));

                            } catch (DateTimeParseException e) {
                                System.out.println("Invalid date format ❌ Use yyyy-MM-dd HH:mm");
                                break;
                            }
                        }

                    }

                    try {
                        boolean created = postService.createPost(post);

                        if (created)
                            System.out.println("Post created successfully ✅");

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage() + " ❌");
                    }

                    break;
                }

                case 2:
                    var posts = postService.getPostsByUser(user.getUserId());

                    if (posts.isEmpty()) {
                        System.out.println("No posts yet.");
                    } else {
                        System.out.println("\n--- Your Posts ---");
                        for (Post p : posts) {
                            if (p.isPinned()) {
                                System.out.print("📌 ");
                            }
                            if (p.getOriginalPostId() != null) {
                                System.out.println("🔁 Shared from @" + p.getOriginalUsername());
                            }

                            System.out.println("ID: " + p.getPostId() + " | [" + p.getCreatedAt() + "] " + p.getContent());
                        }
                    }

                    break;

                case 3:

                    List<Post> allPosts = postService.getFeedPosts(user.getUserId());

                    if (allPosts.isEmpty()) {
                        System.out.println("No posts available.");
                    } else {
                        System.out.println("\n--- Feed ---");

                        for (Post post : allPosts) {

                            if (post.getUserId() != user.getUserId()) {

                                // Increase total impressions every time feed loads
                                postService.incrementViewCount(post.getPostId());

                                // Record unique reach (only inserts once due to unique constraint)
                                postService.recordUniqueView(post.getPostId(), user.getUserId());

                            }


                            System.out.println("[" + post.getPostId() + "] @" + post.getUsername());

                            if (post.isPromotional()) {
                                System.out.println("   🚀 PROMOTIONAL POST");
                            }

                            System.out.println("   👁 " + post.getViewCount() +
                                    "   ❤️ " + post.getLikeCount() +
                                    "   💬 " + post.getCommentCount());

                            System.out.println("   " + post.getCreatedAt());
                            System.out.println("   " + post.getContent());

                            if (post.isPromotional()) {

                                if (post.getProductName() != null && !post.getProductName().trim().isEmpty()) {
                                    System.out.println("   👉 Product: " + post.getProductName());
                                }

                                if (post.getCtaText() != null && !post.getCtaText().trim().isEmpty()) {
                                    System.out.println("   👉 Call To Action: " + post.getCtaText());
                                }
                            }


                            System.out.println("-----------------------------------");
                        }
                    }

                    break;

                case 4: {

                    System.out.println("\nFilter By:");
                    System.out.println("1. PERSONAL");
                    System.out.println("2. CREATOR");
                    System.out.println("3. BUSINESS");

                    int filterChoice = readInt(sc, "Enter choice: ");

                    String selectedType = null;

                    switch (filterChoice) {
                        case 1:
                            selectedType = "PERSONAL";
                            break;
                        case 2:
                            selectedType = "CREATOR";
                            break;
                        case 3:
                            selectedType = "BUSINESS";
                            break;
                        default:
                            System.out.println("Invalid choice ❌");
                            break;
                    }

                    if (selectedType == null) break;

                    List<Post> filteredPosts =
                            postService.getFeedPostsByUserType(user.getUserId(), selectedType);

                    if (filteredPosts.isEmpty()) {
                        System.out.println("No posts found for this type.");
                    } else {

                        System.out.println("\n--- Filtered Feed ---");

                        for (Post post : filteredPosts) {

                            System.out.println("[" + post.getPostId() + "] @" + post.getUsername());

                            if (post.isPromotional()) {
                                System.out.println("   🚀 PROMOTIONAL POST");
                            }

                            System.out.println("   👁 " + post.getViewCount() +
                                    "   ❤️ " + post.getLikeCount() +
                                    "   💬 " + post.getCommentCount());

                            System.out.println("   " + post.getCreatedAt());
                            System.out.println("   " + post.getContent());

                            if (post.isPromotional()) {
                                System.out.println("   👉 Call To Action: " + post.getCtaText());
                            }

                            System.out.println("-----------------------------------");
                        }
                    }

                    break;
                }
                case 5:
                    int likeId = readInt(sc, "Enter Post ID to like: ");


                    try {
                        boolean liked = likeService.likePost(likeId, user.getUserId());

                        if (liked) {
                            System.out.println("Post liked successfully ❤️");
                        }

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }

                    break;

                case 6:
                    int unlikeId = readInt(sc, "Enter Post ID to unlike: ");


                    boolean unliked = likeService.unlikePost(unlikeId, user.getUserId());

                    if (unliked) {
                        System.out.println("Post unliked successfully 💔");
                    } else {
                        System.out.println("You haven't liked this post.");
                    }

                    break;


                case 7:
//                                System.out.print("Enter Post ID to edit: ");
//                                int editId = sc.nextInt();
//                                sc.nextLine();

                    int editId = readInt(sc, "Enter Post ID to edit: ");

                    System.out.print("Enter new content: ");
                    String newContent = sc.nextLine();

                    try {
                        boolean updated = postService.updatePost(editId, user.getUserId(), newContent);

                        if (updated) {
                            System.out.println("Post updated successfully ✅");
                        } else {
                            System.out.println("Post not found or not yours ❌");
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage() + " ❌");
                    }

                    break;

                case 8:
//                                System.out.print("Enter Post ID to delete: ");
                    int deletePostId = readInt(sc, "Enter Post ID to delete: ");


                    boolean postDeleted = postService.deletePost(deletePostId, user.getUserId());

                    if (postDeleted) {
                        System.out.println("Post deleted successfully ✅");
                    } else {
                        System.out.println("Post not found or not yours ❌");
                    }
                    break;

                case 9:
                    try {
                        System.out.print("Enter Post ID to comment: ");
                        int postId = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter your comment: ");
                        String text = sc.nextLine();

                        Comment comment = new Comment(postId, user.getUserId(), text);

                        boolean added = commentService.addComment(comment);

                        if (added) {
                            System.out.println("Comment added successfully 💬");
                        }

                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println(e.getMessage());
                    }

                    break;


                case 10:

                    int postIdToView = readInt(sc, "Enter Post ID to view comments: ");

                    var comments = commentService.getCommentsByPost(postIdToView);

                    if (comments.isEmpty()) {
                        System.out.println("No comments yet.");
                    } else {

                        System.out.println("\n--- Comments ---");

                        int postOwnerId = postService.getPostOwnerId(postIdToView);
                        String ownerType = userService.getUserTypeById(postOwnerId);

                        for (Comment c : comments) {

                            boolean isOwner = c.getUserId() == postOwnerId;

                            if (isOwner &&
                                    (ownerType.equalsIgnoreCase("BUSINESS")
                                            || ownerType.equalsIgnoreCase("CREATOR"))) {

                                System.out.println("\n💼 Official Response");
                                System.out.println("@" + c.getUsername()
                                        + ": " + c.getCommentText());

                            } else {

                                System.out.println("ID: " + c.getCommentId()
                                        + " | USERNAME: @" + c.getUsername()
                                        + " | TIME: " + c.getCreatedAt()
                                        + " | COMMENT: " + c.getCommentText());
                            }
                        }
                    }
                    break;

                case 11:
                    int commentIdToDelete = readInt(sc, "Enter Comment ID to delete: ");

                    boolean commentDeleted = commentService.deleteComment(commentIdToDelete, user.getUserId());

                    if (commentDeleted) {
                        System.out.println("Comment deleted successfully ✅");
                    } else {
                        System.out.println("Comment not found or not yours ❌");
                    }
                    break;

                case 12:

                    System.out.print("Enter Username to follow: ");
                    String usernameToFollow = sc.nextLine();

                    int followId = userService.getUserIdByUsername(usernameToFollow);

                    if (followId == -1) {
                        System.out.println("User does not exist ❌");
                        break;
                    }

                    if (followId == user.getUserId()) {
                        System.out.println("You cannot follow yourself ❌");
                        break;
                    }

                    try {
                        boolean followed = followService.followUser(user.getUserId(), followId);

                        if (followed) {
                            System.out.println("Followed successfully ✅");
                        }

                    } catch (IllegalStateException e) {
                        System.out.println(e.getMessage() + " ❌");
                    }

                    break;


                case 13:

                    System.out.print("Enter Username to unfollow: ");
                    String usernameToUnfollow = sc.nextLine();

                    int unfollowId = userService.getUserIdByUsername(usernameToUnfollow);

                    if (unfollowId == -1) {
                        System.out.println("User does not exist ❌");
                        break;
                    }

                    boolean unfollowed = followService.unfollowUser(user.getUserId(), unfollowId);

                    if (unfollowed) {
                        System.out.println("Unfollowed successfully ✅");
                    } else {
                        System.out.println("You are not following this user ❌");
                    }

                    break;


                case 14: // View Following

                    System.out.println("\n--- Following ---");

                    List<Integer> following = followService.getFollowing(user.getUserId());

                    if (following.isEmpty()) {
                        System.out.println("You are not following anyone.");
                    } else {
                        for (int id : following) {
                            String username = userService.getUsernameById(id);
                            System.out.println("@" + username + " (ID: " + id + ")");
                        }
                    }

                    break;

                case 15: // View Followers

                    System.out.println("\n--- Followers ---");

                    List<Integer> followers = followService.getFollowers(user.getUserId());

                    if (followers.isEmpty()) {
                        System.out.println("No followers yet.");
                    } else {
                        for (int id : followers) {
                            String username = userService.getUsernameById(id);
                            System.out.println("@" + username + " (ID: " + id + ")");
                        }
                    }

                    break;

                case 16:

                    System.out.println("\n--- Your Profile ---");

                    Profile existingProfile = profileService.getProfile(user.getUserId());

                    int postCount = postService.getPostCountByUser(user.getUserId());
                    int followerCount = followService.getFollowerCount(user.getUserId());
                    int followingCount = followService.getFollowingCount(user.getUserId());
                    int totalLikes = likeService.getTotalLikesReceived(user.getUserId());
                    int totalComments = postService.getTotalCommentsReceived(user.getUserId());

                    System.out.println("Username: @" + user.getUsername());

                    if (existingProfile != null) {

                        System.out.println("Full Name: " + existingProfile.getFullName());
                        System.out.println("Bio: " + existingProfile.getBio());
                        System.out.println("Location: " + existingProfile.getLocation());
                        System.out.println("Website: " + existingProfile.getWebsite());
                        if (existingProfile.getProfilePicturePath() != null)
                            System.out.println("Profile Picture Path: " + existingProfile.getProfilePicturePath());
                        else
                            System.out.println("Profile Picture Path: Not set");

                        if (user.getUserType().equalsIgnoreCase("CREATOR")) {

                            System.out.println("\n--- Creator Details ---");
                            System.out.println("Category: " + existingProfile.getCategory());
                            System.out.println("Detailed Bio: " + existingProfile.getDetailedBio());
                            System.out.println("Contact Info: " + existingProfile.getContactInfo());

                        } else if (user.getUserType().equalsIgnoreCase("BUSINESS")) {

                            System.out.println("\n--- Business Details ---");
                            System.out.println("Category: " + existingProfile.getCategory());
                            System.out.println("Detailed Bio: " + existingProfile.getDetailedBio());
                            System.out.println("Business Address: " + existingProfile.getBusinessAddress());
                            System.out.println("Contact Info: " + existingProfile.getContactInfo());
                            System.out.println("Business Hours: " + existingProfile.getBusinessHours());
                            //  Show Business Links
                            BusinessLinkService linkService = new BusinessLinkService();
                            List<BusinessLink> links = linkService.getLinksByBusiness(user.getUserId());

                            System.out.println("\n--- Business Links ---");

                            if (links.isEmpty()) {
                                System.out.println("No links added yet.");
                            } else {
                                for (BusinessLink link : links) {
                                    System.out.println(link.getLinkTitle() + ": " + link.getLinkUrl());
                                }
                            }

                            // Show Product Showcase
                            ProductService productService = new ProductService();
                            List<Product> products = productService.getProductsByBusiness(user.getUserId());

                            System.out.println("\n--- Product Showcase ---");

                            if (products.isEmpty()) {
                                System.out.println("No products added yet.");
                            } else {
                                for (Product p : products) {
                                    System.out.println("ID: " + p.getProductId());
                                    System.out.println("Name: " + p.getProductName());
                                    System.out.println("Price: " + p.getPrice());
                                    System.out.println("Stock: " + p.getStock());
                                    System.out.println("-----------------------------------");
                                }
                            }


                        }

                    } else {
                        System.out.println("Profile not created yet.");
                    }

                    System.out.println("Total Posts: " + postCount);
                    System.out.println("Followers: " + followerCount);
                    System.out.println("Following: " + followingCount);
                    System.out.println("Total Likes Received: " + totalLikes);
                    System.out.println("Total Comments Received: " + totalComments);

                    break;

                case 17:

                    System.out.println("\n--- Edit Profile ---");

                    Profile profile = new Profile();
                    profile.setUserId(user.getUserId());

                    System.out.print("Full Name: ");
                    profile.setFullName(sc.nextLine());

                    System.out.print("Bio: ");
                    profile.setBio(sc.nextLine());

                    System.out.print("Location: ");
                    profile.setLocation(sc.nextLine());

                    System.out.print("Website: ");
                    profile.setWebsite(sc.nextLine());

                    System.out.print("Profile Path: ");
                    profile.setProfilePicturePath(sc.nextLine());

                    if (user.getUserType().equalsIgnoreCase("CREATOR")) {

                        System.out.println("\n--- Creator Fields ---");
                        System.out.print("Category: ");
                        profile.setCategory(sc.nextLine());

                        System.out.print("Detailed Bio: ");
                        profile.setDetailedBio(sc.nextLine());

                        System.out.print("Contact Info: ");
                        profile.setContactInfo(sc.nextLine());

                    } else if (user.getUserType().equalsIgnoreCase("BUSINESS")) {

                        System.out.println("\n--- Business Fields ---");
                        System.out.print("Category: ");
                        profile.setCategory(sc.nextLine());

                        System.out.print("Detailed Bio: ");
                        profile.setDetailedBio(sc.nextLine());

                        System.out.print("Business Address: ");
                        profile.setBusinessAddress(sc.nextLine());

                        System.out.print("Contact Info: ");
                        profile.setContactInfo(sc.nextLine());

                        System.out.print("Business Hours: ");
                        profile.setBusinessHours(sc.nextLine());
                    }

                    boolean updatedProfile = profileService.updateEnhancedProfile(profile);

                    if (updatedProfile) {
                        System.out.println("Profile updated successfully ✅");
                    } else {
                        System.out.println("Failed to update profile ❌");
                    }

                    break;


                case 18:
                    System.out.print("Enter username to search: ");
                    String keyword = sc.nextLine();

                    try {
                        var users = userService.searchUsers(keyword, user.getUserId());

                        if (users.isEmpty()) {
                            System.out.println("No users found.");
                        } else {
                            System.out.println("\n--- Search Results ---");
                            for (User u : users) {
                                System.out.println("@" + u.getUsername() + " (ID: " + u.getUserId() + ")");
                            }
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage() + " ❌");
                    }
                    break;

                case 19: {

                    System.out.print("Enter username to view profile: ");
                    String viewUsername = sc.nextLine();

                    int viewUserId = userService.getUserIdByUsername(viewUsername);

                    if (viewUserId == -1) {
                        System.out.println("User does not exist ❌");
                        break;
                    }

                    // 🔐 Check privacy
                    boolean isPrivate = userService.isAccountPrivate(viewUserId);

                    if (isPrivate) {

                        boolean isConnected =
                                connectionService.areUsersConnected(user.getUserId(), viewUserId);

                        if (!isConnected && user.getUserId() != viewUserId) {
                            System.out.println("🔒 This account is private. You must be connected to view profile.");
                            break;
                        }
                    }

                    Profile otherProfile = profileService.getProfile(viewUserId);
                    BusinessLinkService linkService = new BusinessLinkService();
                    String userType = userService.getUserTypeById(viewUserId);



                    int otherPostCount = postService.getPostCountByUser(viewUserId);
                    int otherFollowerCount = followService.getFollowerCount(viewUserId);
                    int otherFollowingCount = followService.getFollowingCount(viewUserId);

                    System.out.println("\n--- User Profile ---");
                    System.out.println("Username: @" + viewUsername);

                    if (otherProfile != null) {
                        System.out.println("Full Name: " + otherProfile.getFullName());
                        System.out.println("Bio: " + otherProfile.getBio());
                        System.out.println("Location: " + otherProfile.getLocation());
                        System.out.println("Website: " + otherProfile.getWebsite());
                        // Show enhanced fields based on account type
                        if (userType.equalsIgnoreCase("CREATOR")) {

                            System.out.println("\n--- Creator Details ---");
                            System.out.println("Category: " + otherProfile.getCategory());
                            System.out.println("Detailed Bio: " + otherProfile.getDetailedBio());
                            System.out.println("Contact Info: " + otherProfile.getContactInfo());

                        } else if (userType.equalsIgnoreCase("BUSINESS")) {

                            System.out.println("\n--- Business Details ---");
                            System.out.println("Category: " + otherProfile.getCategory());
                            System.out.println("Detailed Bio: " + otherProfile.getDetailedBio());
                            System.out.println("Business Address: " + otherProfile.getBusinessAddress());
                            System.out.println("Contact Info: " + otherProfile.getContactInfo());
                            System.out.println("Business Hours: " + otherProfile.getBusinessHours());
                        }

                        // Show Business Links if BUSINESS account
                        if (userType.equalsIgnoreCase("BUSINESS"))
                        {

                            List<BusinessLink> links = linkService.getLinksByBusiness(viewUserId);

                            System.out.println("\n--- Business Links ---");

                            if (links.isEmpty()) {
                                System.out.println("No links added.");
                            } else {
                                for (BusinessLink link : links) {
                                    System.out.println(link.getLinkTitle() + ": " + link.getLinkUrl());
                                }
                            }

                            // Show Product Showcase
                            ProductService productService = new ProductService();
                            List<Product> products = productService.getProductsByBusiness(viewUserId);

                            System.out.println("\n--- Product Showcase ---");

                            if (products.isEmpty()) {
                                System.out.println("No products added.");
                            } else {
                                for (Product p : products) {
                                    System.out.println("ID: " + p.getProductId());
                                    System.out.println("Name: " + p.getProductName());
                                    System.out.println("Price: " + p.getPrice());
                                    System.out.println("Stock: " + p.getStock());
                                    System.out.println("-----------------------------------");
                                }
                            }

                        }

                    } else {
                        System.out.println("Profile not created yet.");
                    }

                    System.out.println("Total Posts: " + otherPostCount);
                    System.out.println("Followers: " + otherFollowerCount);
                    System.out.println("Following: " + otherFollowingCount);

                    break;
                }
                case 20: {

                    System.out.print("Enter hashtag (without #): ");
                    String tag = sc.nextLine().toLowerCase();

                    try {
                        List<Post> postsByTag = postService.getPostsByHashtag(tag);

                        if (postsByTag.isEmpty()) {
                            System.out.println("No posts found for #" + tag);
                        } else {
                            System.out.println("\n--- Posts with #" + tag + " ---");

                            for (Post p : postsByTag) {
                                System.out.println("[" + p.getPostId() + "] @" + p.getUsername());

                                if (p.getOriginalPostId() != null) {
                                    System.out.println("🔁 Shared from @" + p.getOriginalUsername());
                                }

                                System.out.println("   ❤️ " + p.getLikeCount() +
                                        "   💬 " + p.getCommentCount());
                                System.out.println("   " + p.getCreatedAt());
                                System.out.println("   " + p.getContent());
                                System.out.println("-----------------------------------");
                            }
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage() + " ❌");
                    }

                    break;
                }

                case 21: {

                    // Step 1: Show Feed First
                    List<Post> feedPosts = postService.getFeedPosts(user.getUserId());

                    if (feedPosts.isEmpty()) {
                        System.out.println("No posts available to share.");
                        break;
                    }

                    System.out.println("\n--- Feed (Select Post to Share) ---");

                    for (Post p : feedPosts) {

                        System.out.println("[" + p.getPostId() + "] @" + p.getUsername());

                        if (p.getOriginalPostId() != null) {
                            System.out.println("🔁 Shared from @" + p.getOriginalUsername());
                        }

                        System.out.println("   ❤️ " + p.getLikeCount() +
                                "   💬 " + p.getCommentCount());
                        System.out.println("   " + p.getCreatedAt());
                        System.out.println("   " + p.getContent());
                        System.out.println("-----------------------------------");
                    }

                    // Step 2: Ask for Post ID
                    int shareId = readInt(sc, "Enter Post ID to share: ");

                    try {

                        if (postService.sharePost(shareId, user.getUserId())) {
                            System.out.println("Post shared/Reposted successfully 🔁");
                        }

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }

                    break;
                }


                case 22:

                    HashtagService hashtagService = new HashtagService();
                    List<String> trending = hashtagService.getTrendingHashtags();

                    if (trending.isEmpty()) {
                        System.out.println("No trending hashtags yet.");
                    } else {
                        System.out.println("\n🔥 --- Trending Hashtags ---");

                        for (String tag : trending) {
                            System.out.println(tag);
                        }
                    }

                    break;

                case 23:

                    System.out.print("Enter Username to send request: ");
                    String targetUsername = sc.nextLine();

                    int receiverId = userService.getUserIdByUsername(targetUsername);

                    if (receiverId == -1) {
                        System.out.println("User does not exist ❌");
                        break;
                    }

                    try {

                        boolean sent = connectionService.sendRequest(
                                user.getUserId(),
                                receiverId
                        );

                        if (sent) {
                            System.out.println("Connection request sent successfully ✅");
                        }

                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println(e.getMessage() + " ❌");
                    }

                    break;

                case 24:

                    var pending = connectionService.viewPendingRequests(user.getUserId());

                    if (pending.isEmpty()) {
                        System.out.println("No pending requests.");
                    } else {
                        System.out.println("\n--- Pending Requests ---");

                        for (var req : pending) {
                            System.out.println("Request ID: " + req.getConnectionId()
                                    + " | @" + req.getUsername());
                        }
                    }

                    break;

                case 25:
                    System.out.print("Enter Username to accept: ");
                    String acceptUsername = sc.nextLine();

                    try {
                        if (connectionService.acceptRequestByUsername(user.getUserId(), acceptUsername)) {
                            System.out.println("Connection accepted ✅");
                        } else {
                            System.out.println("Failed to accept ❌");
                        }
                    } catch (Exception e) {
                        System.out.println(e.getMessage() + " ❌");
                    }
                    break;

                case 26:
                    System.out.print("Enter Username to reject: ");
                    String rejectUsername = sc.nextLine();

                    try {
                        if (connectionService.rejectConnection(user.getUserId(), rejectUsername)) {
                            System.out.println("Connection rejected ❌");
                        } else {
                            System.out.println("Failed to reject ❌");
                        }
                    } catch (Exception e) {
                        System.out.println(e.getMessage() + " ❌");
                    }
                    break;

                case 27:
                    List<String> connections = connectionService.viewMyConnections(user.getUserId());

                    if (connections.isEmpty()) {
                        System.out.println("No connections yet.");
                    } else {
                        System.out.println("\n--- My Connections ---");
                        for (String username : connections) {
                            System.out.println("@" + username);
                        }
                    }
                    break;

                case 28:
                    System.out.print("Enter Username to remove: ");
                    String username = sc.nextLine();

                    int otherUserId = userService.getUserIdByUsername(username);

                    if (otherUserId == -1) {
                        System.out.println("User does not exist ❌");
                        break;
                    }

                    try {
                        if (connectionService.removeConnection(user.getUserId(), otherUserId)) {
                            System.out.println("Connection removed successfully ❌");
                        }
                    } catch (Exception e) {
                        System.out.println(e.getMessage() + " ❌");
                    }

                    break;

                case 29:

                    System.out.print("Enter current password: ");
                    String currentPassword = sc.nextLine();

                    System.out.print("Enter new password: ");
                    String newPassword = sc.nextLine();

                    try {
                        boolean changed = userService.changePassword(
                                user.getUserId(),
                                currentPassword,
                                newPassword
                        );

                        if (changed) {
                            System.out.println("Password changed successfully ✅");
                        }

                    } catch (Exception e) {
                        System.out.println(e.getMessage() + " ❌");
                    }

                    break;

                case 30:

                    if (!user.getUserType().equalsIgnoreCase("PERSONAL")) {
                        System.out.println("Creator and Business accounts are always public 🌍");
                        break;
                    }

                    boolean isPrivate = userService.isAccountPrivate(user.getUserId());

                    System.out.println("\nCurrent Account Status: " +
                            (isPrivate ? "🔒 Private" : "🌍 Public"));

                    System.out.print("Do you want to toggle privacy? (yes/no): ");
                    String choiceToggle = sc.nextLine().trim().toLowerCase();

                    if (choiceToggle.equals("yes")) {

                        boolean updated = userService.togglePrivacy(user.getUserId());

                        if (updated) {
                            boolean newStatus = userService.isAccountPrivate(user.getUserId());
                            System.out.println("Account is now " +
                                    (newStatus ? "🔒 Private" : "🌍 Public") + " ✅");
                        } else {
                            System.out.println("Failed to update privacy ❌");
                        }

                    } else {
                        System.out.println("No changes made.");
                    }

                    break;

                case 31:

                    List<Notification> notifications =
                            notificationService.getAllNotifications(user.getUserId());

                    if (notifications.isEmpty()) {
                        System.out.println("\nNo notifications yet.");
                        break;
                    }

                    System.out.println("\n--- Notifications ---");

                    for (Notification n : notifications) {

                        String status = (n.getIsRead() == 0) ? "🔵 UNREAD" : "⚪ READ";

                        System.out.println("[" + n.getNotificationId() + "] "
                                + status + " | "
                                + n.getCreatedAt() + " | "
                                + n.getMessage());
                    }

                    System.out.println("\n1. Mark One As Read");
                    System.out.println("2. Mark All As Read");
                    System.out.println("3. Back");

                    System.out.print("Enter choice: ");
                    int notifChoice = sc.nextInt();
                    sc.nextLine();

                    switch (notifChoice) {

                        case 1: {
                            System.out.print("Enter Notification ID: ");
                            int notifId = sc.nextInt();
                            sc.nextLine();

                            boolean updated =
                                    notificationService.markAsRead(notifId, user.getUserId());

                            if (updated)
                                System.out.println("Marked as read ✅");
                            else
                                System.out.println("Notification not found or already read ❌");

                            break;
                        }
                        case 2: {
                            int updated = notificationService.markAllAsRead(user.getUserId());

                            if (updated > 0) {
                                System.out.println("All unread notifications marked as read ✅");
                            } else {
                                System.out.println("No unread notifications to mark ✔");
                            }

                            break;
                        }
                        case 3:
                            break;

                        default:
                            System.out.println("Invalid choice ❌");
                    }

                    break;

                case 32: {

                    int postIdToPin = readInt(sc, "Enter Post ID to pin: ");

                    try {

                        if (postService.pinPost(postIdToPin, user.getUserId())) {
                            System.out.println("Post pinned successfully 📌");
                        }

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }

                    break;
                }

                case 33: {

                    int postIdToUnpin = readInt(sc, "Enter Post ID to unpin: ");

                    try {

                        if (postService.unpinPost(postIdToUnpin, user.getUserId())) {
                            System.out.println("Post unpinned successfully ❌");
                        }

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }

                    break;
                }

//                case 34:
//                    loggedIn = false;
//                    System.out.println("Logged out successfully 👋");
//                    break;


                default:
                    System.out.println("Invalid choice ❌");

            }
        }
    }

    protected void showExtraOptions(int startNumber) {

        // default = nothing
    }

    protected int getExtraOptionCount() {
        return 0;
    }


    protected boolean handleExtraOption(int choice, User user, Scanner sc) {
        return false; // default = not handled
    }

}
