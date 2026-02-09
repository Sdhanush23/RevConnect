package com.revconnect.util;

import com.revconnect.model.Post;
import java.util.List;

public class PostPrinter {

    public static void printPosts(List<Post> posts) {

        for (Post post : posts) {

            System.out.println("[" + post.getPostId() + "] @" + post.getUsername());

            if (post.isPromotional()) {
                System.out.println("📢 PROMOTIONAL POST");
            }

            System.out.println("   ❤️ " + post.getLikeCount() +
                    "   💬 " + post.getCommentCount() +
                    "   🔁 " + post.getShareCount() +
                    "   👁 " + post.getViewCount());

            System.out.println("   " + post.getCreatedAt());
            System.out.println("   " + post.getContent());

            if (post.isPromotional() && post.getCtaText() != null) {
                System.out.println("👉 " + post.getCtaText());
            }

            System.out.println("-----------------------------------");
        }
    }
}
