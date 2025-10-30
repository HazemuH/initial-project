package com.biomedilab.common.constant;

public final class RegexConstant {

    public static final String ALPHANUMERIC_SPECIAL_CHARACTER = "[a-zA-Z0-9-/. ]+";

    public static final String ALPHANUMERIC_SPACE = "[a-zA-Z0-9 ]+";

    public static final String ALPHANUMERIC = "[a-zA-Z0-9]+";

    public static final String CHRARACTER_SPACE = "[a-zA-Z ]+";

    public static final String CHARACTER = "[a-zA-Z]+";

    public static final String DD_MM_YYYY_FORMAT = "(^(((0[1-9]|1[0-9]|2[0-8])[-](0[1-9]|1[012]))"
        + "|((29|30|31)[--](0[13578]|1[02]))|((29|30)[\\-](0[4,6,9]|11)))[-](19|[2-9][0-9])"
        + "\\d\\d$)|(^29[-]02[-](19|[2-9][0-9])"
        + "(00|04|08|12|16|20|24|28|32|36|40|44|48|52|56|60|64|68|72|76|80|84|88|92|96)$)";

    public static final String NUMERIC = "\\d+";

    public static final String PHONE = "^[+]{1}[0-9-() ]+";

    public static final String NPWP_FORMAT = "[0-9.-]+";

    public static final String HH_MM_FORMAT = "^([0-1][0-9]|2[0-3]):([0-5][0-9])$";

    public static final String HH_MM_SS_FORMAT = "^([0-1][0-9]|2[0-3]):([0-5][0-9]):([0-5][0-9])$";

    public static final String OFFSET_FORMAT = "([+-][0-1][0-9]|[+-]2[0-3]):([0-5][0-9])";

    public static final String SPACE = "\\s+";

    private RegexConstant() {

    }
}
