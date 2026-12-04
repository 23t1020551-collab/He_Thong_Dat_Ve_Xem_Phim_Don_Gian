// Cau hinh thanh toan VNPay Sandbox (thanh toan tu dong cho khach dat online).
// !!! TOM DIEN 2 DONG DUOI BANG MA CUA MINH !!!
// Dang ky merchant test (mien phi) tai: https://sandbox.vnpayment.vn/devreg/
// VNPay se gui vnp_TmnCode + vnp_HashSecret qua email dang ky.
// KHONG dung ma mau tren mang (vi du TMN NWC83CLJ) — do la ma cua nguoi khac.
// Sandbox chi de DEMO / van dap: the test khong tru tien that.
// Muon nhan tien that thi phai ky hop dong voi VNPay va doi sang moi truong
// production (PAY_URL + TMN_CODE + HASH_SECRET that).
package utils;

public class VNPayConfig {

    // Ma merchant test cua rieng ban (lay tu email VNPay gui sau khi dang ky).
    public static final String TMN_CODE = "YOUR_TMN_CODE";

    // Khoa bi mat de ky HMAC-SHA512 (lay tu email VNPay, KHONG dua cho ai).
    public static final String HASH_SECRET = "YOUR_HASH_SECRET";

    // Trang thanh toan sandbox cua VNPay.
    public static final String PAY_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";

    public static final String VERSION = "2.1.0";
    public static final String COMMAND = "pay";
    public static final String CURR_CODE = "VND";
    public static final String ORDER_TYPE = "other";
    public static final String LOCALE = "vn";
}
