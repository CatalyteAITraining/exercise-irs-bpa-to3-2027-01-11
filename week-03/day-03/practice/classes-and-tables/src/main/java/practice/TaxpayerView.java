package practice;

/** What the rest of a program sees of a taxpayer: a plain record, with no tie to the table. */
public record TaxpayerView(String fullName, String city) { }
