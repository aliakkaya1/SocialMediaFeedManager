import java.io.*;
import java.util.ArrayList;
public class FeedManager {
    private MyHashMap<String, User> users;
    private MyHashMap<String, Post> posts;

    public FeedManager() {
        this.users = new MyHashMap<>();
        this.posts = new MyHashMap<>();
    }

    public void createUser(String userId) {
        if (users.containsKey(userId)) {
            throw new IllegalArgumentException("Some error occurred in create_user.");
        }
        users.put(userId, new User(userId));
    }

    public void createPost(String userId, String postId, String content) {
        User user = users.get(userId);
        if (user == null || posts.containsKey(postId)) {
            throw new IllegalArgumentException("Some error occurred in create_post.");
        }
        Post post = new Post(postId, content, user);
        posts.put(postId, post);
        user.addPost(post);
    }

    public void followUser(String followerId, String followeeId) {
        User follower = users.get(followerId);
        User followee = users.get(followeeId);
        if (follower == null || followee == null) {
            throw new IllegalArgumentException("Some error occurred in follow_user.");
        }
        follower.follow(followee);
    }

    public void unfollowUser(String followerId, String followeeId) {
        User follower = users.get(followerId);
        User followee = users.get(followeeId);
        if (follower == null || followee == null) {
            throw new IllegalArgumentException("Some error occurred in unfollow_user.");
        }
        follower.unfollow(followee);
    }

    public boolean toggleLike(String userId, String postId) {
        User user = users.get(userId);
        Post post = posts.get(postId);
        if (user == null || post == null) {
            throw new IllegalArgumentException("Some error occurred in toggle_like.");
        }

        boolean alreadyLiked = user.hasLikedPost(post);
        post.toggleLike(user);

        if (alreadyLiked) {
            user.unlikePost(post);
        } else {
            user.likePost(post);
        }

        user.seePost(post); // Liking a post counts as seeing it

        return !alreadyLiked; // Returns true if the post is now liked, false if unliked
    }

    public void seePost(String userId, String postId) {
        User user = users.get(userId);
        Post post = posts.get(postId);

        if (user == null || post == null) {
            throw new IllegalArgumentException("Some error occurred in see_post.");
        }

        user.seePost(post); // Mark the post as seen
    }

    public void seeAllPostsFromUser(String viewerId, String viewedId) {
        User viewer = users.get(viewerId);
        User viewed = users.get(viewedId);

        if (viewer == null || viewed == null) {
            throw new IllegalArgumentException("Some error occurred in see_all_posts_from_user.");
        }

        MyArrayList<Post> viewedPosts = viewed.getPosts();
        for (int i = 0; i < viewedPosts.size(); i++) {
            viewer.seePost(viewedPosts.get(i));
        }
    }

    public MyArrayList<Post> generateFeed(String userId, int feedCount) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Some error occurred in generate_feed.");
        }

        MyPriorityQueue<Post> feedQueue = new MyPriorityQueue<>();
        MyHashSet<User> following = user.getFollowing();
        MyHashSet<Post> seenPosts = user.getSeenPosts();

        MyArrayList<User> followingList = following.toArray();
        for (int i = 0; i < followingList.size(); i++) {
            User followee = followingList.get(i);
            MyArrayList<Post> followeePosts = followee.getPosts();
            for (int j = 0; j < followeePosts.size(); j++) {
                Post post = followeePosts.get(j);
                if (!seenPosts.contains(post)) {
                    feedQueue.add(post);
                }
            }
        }

        MyArrayList<Post> feed = new MyArrayList<>();
        while (!feedQueue.isEmpty() && feed.size() < feedCount) {
            feed.add(feedQueue.poll());
        }
        return feed;
    }

    public void scrollThroughFeed(String userId, int num, MyArrayList<Integer> likes) throws Exception {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Some error occurred in scroll_through_feed.");
        }

        MyPriorityQueue<Post> feedQueue = new MyPriorityQueue<>();
        MyHashSet<User> following = user.getFollowing();
        MyHashSet<Post> seenPosts = user.getSeenPosts();

        MyArrayList<User> followingList = following.toArray();
        for (int i = 0; i < followingList.size(); i++) {
            User followee = followingList.get(i);
            MyArrayList<Post> followeePosts = followee.getPosts();
            for (int j = 0; j < followeePosts.size(); j++) {
                Post post = followeePosts.get(j);
                if (!seenPosts.contains(post)) {
                    feedQueue.add(post);
                }
            }
        }

        int count = 0;
        while (count < num && !feedQueue.isEmpty()) {
            Post post = feedQueue.poll();
            int likeAction = likes.get(count);
            if (likeAction == 1) {
                toggleLike(userId, post.getPostId());
            } else {
                user.seePost(post); // Mark as seen
            }
            count++;
        }

        if (count < num) {
            throw new Exception("No more posts in feed.");
        }
    }

    public MyArrayList<Post> sortUserPosts(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Some error occurred in sort_posts.");
        }

        if (user.getPosts().size() == 0) {
            return null; // No posts from user
        }

        MyArrayList<Post> userPosts = user.getPosts();
        sort(userPosts);
        return userPosts;
    }

    public void processFile(String inputFile, String outputFile) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(inputFile), "UTF-8"));
        BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile));
        String line;

        while ((line = reader.readLine()) != null) {
            line = line.replace("\r", "").trim();
            if (line.length() == 0) {
                continue; // Skip empty lines
            }
            String[] parts = line.split("\\s+");
            if (parts.length == 0) {
                continue; // Skip if no parts
            }
            String operation = parts[0].trim();

            // Remove BOM if present
            if (operation.startsWith("\uFEFF")) {
                operation = operation.substring(1);
            }

            try {
                switch (operation) {
                    case "create_user":
                        if (parts.length < 2) {
                            throw new IllegalArgumentException("Some error occurred in create_user.");
                        }
                        createUser(parts[1]);
                        writer.write("Created user with Id " + parts[1] + ".\n");
                        break;
                    case "follow_user":
                        if (parts.length < 3) {
                            throw new IllegalArgumentException("Some error occurred in follow_user.");
                        }
                        followUser(parts[1], parts[2]);
                        writer.write(parts[1] + " followed " + parts[2] + ".\n");
                        break;
                    case "unfollow_user":
                        if (parts.length < 3) {
                            throw new IllegalArgumentException("Some error occurred in unfollow_user.");
                        }
                        unfollowUser(parts[1], parts[2]);
                        writer.write(parts[1] + " unfollowed " + parts[2] + ".\n");
                        break;
                    case "create_post":
                        if (parts.length < 4) {
                            throw new IllegalArgumentException("Some error occurred in create_post.");
                        }
                        createPost(parts[1], parts[2], parts[3]);
                        writer.write(parts[1] + " created a post with Id " + parts[2] + ".\n");
                        break;
                    case "see_post":
                        if (parts.length < 3) {
                            throw new IllegalArgumentException("Some error occurred in see_post.");
                        }
                        seePost(parts[1], parts[2]);
                        writer.write(parts[1] + " saw " + parts[2] + ".\n");
                        break;
                    case "see_all_posts_from_user":
                        if (parts.length < 3) {
                            throw new IllegalArgumentException("Some error occurred in see_all_posts_from_user.");
                        }
                        seeAllPostsFromUser(parts[1], parts[2]);
                        writer.write(parts[1] + " saw all posts of " + parts[2] + ".\n");
                        break;
                    case "toggle_like":
                        if (parts.length < 3) {
                            throw new IllegalArgumentException("Some error occurred in toggle_like.");
                        }
                        boolean nowLiked = toggleLike(parts[1], parts[2]);
                        if (nowLiked) {
                            writer.write(parts[1] + " liked " + parts[2] + ".\n");
                        } else {
                            writer.write(parts[1] + " unliked " + parts[2] + ".\n");
                        }
                        break;
                    case "generate_feed":
                        if (parts.length < 3) {
                            throw new IllegalArgumentException("Some error occurred in generate_feed.");
                        }
                        generateFeedOutput(parts[1], Integer.parseInt(parts[2]), writer);
                        break;
                    case "scroll_through_feed":
                        if (parts.length < 4) {
                            throw new IllegalArgumentException("Some error occurred in scroll_through_feed.");
                        }
                        scrollThroughFeedOutput(parts, writer);
                        break;
                    case "sort_posts":
                        if (parts.length < 2) {
                            throw new IllegalArgumentException("Some error occurred in sort_posts.");
                        }
                        sortPostsOutput(parts[1], writer);
                        break;
                    default:
                        // Unknown operation, but as per project, we should not log anything
                        break;
                }
            } catch (IllegalArgumentException e) {
                writer.write(e.getMessage() + "\n");
            } catch (Exception e) {
                writer.write(e.getMessage() + "\n");
            }
        }

        reader.close();
        writer.close();
    }

    private void generateFeedOutput(String userId, int num, BufferedWriter writer) throws IOException {
        try {
            MyArrayList<Post> feed = generateFeed(userId, num);
            writer.write("Feed for " + userId + ":\n");
            for (int i = 0; i < feed.size(); i++) {
                Post post = feed.get(i);
                writer.write("Post ID: " + post.getPostId() + ", Author: " + post.getOwner().getUserId() + ", Likes: " + post.getLikes() + "\n");
            }
            if (feed.size() < num) {
                writer.write("No more posts available for " + userId + ".\n");
            }
        } catch (IllegalArgumentException e) {
            writer.write(e.getMessage() + "\n");
        }
    }

    private void scrollThroughFeedOutput(String[] parts, BufferedWriter writer) throws IOException {
        String userId = parts[1];
        int num = Integer.parseInt(parts[2]);

        if (parts.length < 3 + num) {
            throw new IllegalArgumentException("Some error occurred in scroll_through_feed.");
        }

        MyArrayList<Integer> likes = new MyArrayList<>();
        for (int i = 3; i < 3 + num; i++) {
            likes.add(Integer.parseInt(parts[i]));
        }

        User user = users.get(userId);
        if (user == null) {
            writer.write("Some error occurred in scroll_through_feed.\n");
            return;
        }

        // Updated line with colon
        writer.write(userId + " is scrolling through feed:\n");

        MyPriorityQueue<Post> feedQueue = new MyPriorityQueue<>();
        MyHashSet<User> following = user.getFollowing();
        MyHashSet<Post> seenPosts = user.getSeenPosts();

        MyArrayList<User> followingList = following.toArray();
        for (int i = 0; i < followingList.size(); i++) {
            User followee = followingList.get(i);
            MyArrayList<Post> followeePosts = followee.getPosts();
            for (int j = 0; j < followeePosts.size(); j++) {
                Post post = followeePosts.get(j);
                if (!seenPosts.contains(post)) {
                    feedQueue.add(post);
                }
            }
        }

        int count = 0;
        try {
            while (count < num && !feedQueue.isEmpty()) {
                Post post = feedQueue.poll();
                int likeAction = likes.get(count);
                if (likeAction == 1) {
                    toggleLike(userId, post.getPostId());
                    writer.write(userId + " saw " + post.getPostId() + " while scrolling and clicked the like button.\n");
                } else {
                    user.seePost(post); // Mark as seen
                    writer.write(userId + " saw " + post.getPostId() + " while scrolling.\n");
                }
                count++;
            }

            if (count < num) {
                writer.write("No more posts in feed.\n");
            }
        } catch (Exception e) {
            writer.write("No more posts in feed.\n");
        }
    }


    private void sortPostsOutput(String userId, BufferedWriter writer) throws IOException {
        try {
            MyArrayList<Post> sortedPosts = sortUserPosts(userId);
            if (sortedPosts == null) {
                writer.write("No posts from " + userId + ".\n");
                return;
            }
            writer.write("Sorting " + userId + "'s posts:\n");
            for (int i = 0; i < sortedPosts.size(); i++) {
                Post post = sortedPosts.get(i);
                writer.write(post.getPostId() + ", Likes: " + post.getLikes() + "\n");
            }
        } catch (IllegalArgumentException e) {
            writer.write(e.getMessage() + "\n");
        }
    }

    public void sort(MyArrayList<Post> list) {
        int n = list.size();
        for (int i = 1; i < n; ++i) {
            Post key = list.get(i);
            int j = i - 1;

            while (j >= 0 && list.get(j).compareTo(key) > 0) {
                list.set(j + 1, list.get(j));
                j = j - 1;
            }
            list.set(j + 1, key);
        }
    }
}
