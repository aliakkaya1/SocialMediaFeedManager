public class User {
    private String userId;
    private MyHashSet<User> following;
    private MyHashSet<User> followers;
    private MyArrayList<Post> posts;
    private MyHashSet<Post> seenPosts;
    private MyHashSet<Post> likedPosts;

    public User(String userId) {
        this.userId = userId;
        this.following = new MyHashSet<>();
        this.followers = new MyHashSet<>();
        this.posts = new MyArrayList<>();
        this.seenPosts = new MyHashSet<>();
        this.likedPosts = new MyHashSet<>();
    }

    public String getUserId() {
        return userId;
    }

    public MyHashSet<User> getFollowing() {
        return following;
    }

    public MyHashSet<User> getFollowers() {
        return followers;
    }

    public MyArrayList<Post> getPosts() {
        return posts;
    }

    public MyHashSet<Post> getSeenPosts() {
        return seenPosts;
    }

    public MyHashSet<Post> getLikedPosts() {
        return likedPosts;
    }

    public void follow(User otherUser) {
        if (this == otherUser || following.contains(otherUser)) {
            throw new IllegalArgumentException("Some error occurred in follow_user.");
        }
        following.add(otherUser);
        otherUser.followers.add(this);
    }

    public void unfollow(User otherUser) {
        if (this == otherUser || !following.contains(otherUser)) {
            throw new IllegalArgumentException("Some error occurred in unfollow_user.");
        }
        following.remove(otherUser);
        otherUser.followers.remove(this);
    }

    public void addPost(Post post) {
        posts.add(post);
    }

    public void seePost(Post post) {
        seenPosts.add(post);
    }

    public boolean hasLikedPost(Post post) {
        return likedPosts.contains(post);
    }

    public void likePost(Post post) {
        likedPosts.add(post);
    }

    public void unlikePost(Post post) {
        likedPosts.remove(post);
    }
}
