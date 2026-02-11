public class Post implements Comparable<Post> {
    private String postId;
    private String content;
    private User owner;
    private int likes;
    private MyHashSet<User> likedBy;

    public Post(String postId, String content, User owner) {
        this.postId = postId;
        this.content = content;
        this.owner = owner;
        this.likes = 0;
        this.likedBy = new MyHashSet<>();
    }

    public String getPostId() {
        return postId;
    }

    public String getContent() {
        return content;
    }

    public User getOwner() {
        return owner;
    }

    public int getLikes() {
        return likes;
    }

    public MyHashSet<User> getLikedBy() {
        return likedBy;
    }

    public void toggleLike(User user) {
        if (likedBy.contains(user)) {
            likedBy.remove(user);
            likes--;
        } else {
            likedBy.add(user);
            likes++;
        }
    }

    @Override
    public int compareTo(Post other) {
        if (this.likes != other.likes) {
            return Integer.compare(other.likes, this.likes); // Descending order of likes
        }
        return other.postId.compareTo(this.postId); // Descending lex order of post IDs
    }
}
