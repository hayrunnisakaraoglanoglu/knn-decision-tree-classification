package com.market.model;

public class UserRecord {

    private String clientCode;
    private String gender;
    private double lineNetTotal;
    private String brand;
    private int brandCode;
    private String category;

    private double genderEncoded;
    private double lineNetNormalized;
    private double brandCodeNormalized;

    public UserRecord(String clientCode, String gender, double lineNetTotal,
                      String brand, int brandCode, String category) {
        this.clientCode = clientCode;
        this.gender = gender;
        this.lineNetTotal = lineNetTotal;
        this.brand = brand;
        this.brandCode = brandCode;
        this.category = category;
    }

    public String getClientCode()          { return clientCode; }
    public String getGender()              { return gender; }
    public double getLineNetTotal()        { return lineNetTotal; }
    public String getBrand()               { return brand; }
    public int getBrandCode()              { return brandCode; }
    public String getCategory()            { return category; }
    public double getGenderEncoded()       { return genderEncoded; }
    public double getLineNetNormalized()   { return lineNetNormalized; }
    public double getBrandCodeNormalized() { return brandCodeNormalized; }

    public void setGenderEncoded(double v)        { this.genderEncoded = v; }
    public void setLineNetNormalized(double v)    { this.lineNetNormalized = v; }
    public void setBrandCodeNormalized(double v)  { this.brandCodeNormalized = v; }

    @Override
    public String toString() {
        return "UserRecord{client='" + clientCode + "', gender='" + gender +
               "', total=" + lineNetTotal + ", category='" + category + "'}";
    }
}