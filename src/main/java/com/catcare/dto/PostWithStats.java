package com.catcare.dto;

import com.catcare.entity.Post;

public class PostWithStats {

    private final Post post;
    private final long likeCount;
    private final long commentCount;
    private final boolean likedByCurrentUser;

    public PostWithStats(Post post, long likeCount, long commentCount, boolean likedByCurrentUser) {
        this.post = post;
        this.likeCount = likeCount;
        this.commentCount = commentCount;
        this.likedByCurrentUser = likedByCurrentUser;
    }

    public Post getPost() { return post; }
    public long getLikeCount() { return likeCount; }
    public long getCommentCount() { return commentCount; }
    public boolean isLikedByCurrentUser() { return likedByCurrentUser; }
}
