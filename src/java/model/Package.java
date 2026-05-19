package model;

public class Package {

    private int packageId;
    private String packageName;
    private double price;
    private int duration;
    private String status;
    private String imageUrl;

    public Package() {
    }

    public Package(int packageId, String packageName, double price, int duration, String status, String imageUrl) {
        this.packageId = packageId;
        this.packageName = packageName;
        this.price = price;
        this.duration = duration;
        this.status = status;
        this.imageUrl = imageUrl;
    }

    public int getPackageId() {
        return packageId;
    }

    public void setPackageId(int packageId) {
        this.packageId = packageId;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Override
    public String toString() {
        return "Package{"
                + "packageId=" + packageId
                + ", packageName='" + packageName + '\''
                + ", price=" + price
                + ", duration=" + duration
                + ", status='" + status
                + ", imageUrl='" + imageUrl+ '\''
                + '}';
    }
}
