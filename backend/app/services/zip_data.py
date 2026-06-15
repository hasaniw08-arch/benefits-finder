# Fallback ZIP to location mapping for common test ZIPs when HUD token unavailable
FALLBACK_ZIP_MAP: dict[str, dict[str, str]] = {
    "20001": {"state": "DC", "state_name": "District of Columbia", "county": "District of Columbia", "county_fips": "11001"},
    "20002": {"state": "DC", "state_name": "District of Columbia", "county": "District of Columbia", "county_fips": "11001"},
    "90210": {"state": "CA", "state_name": "California", "county": "Los Angeles County", "county_fips": "06037"},
    "77001": {"state": "TX", "state_name": "Texas", "county": "Harris County", "county_fips": "48201"},
    "24153": {"state": "VA", "state_name": "Virginia", "county": "Salem city", "county_fips": "51775"},
    "22101": {"state": "VA", "state_name": "Virginia", "county": "Fairfax County", "county_fips": "51059"},
    "10001": {"state": "NY", "state_name": "New York", "county": "New York County", "county_fips": "36061"},
    "60601": {"state": "IL", "state_name": "Illinois", "county": "Cook County", "county_fips": "17031"},
    "33101": {"state": "FL", "state_name": "Florida", "county": "Miami-Dade County", "county_fips": "12086"},
    "98101": {"state": "WA", "state_name": "Washington", "county": "King County", "county_fips": "53033"},
}

STATE_NAMES = {
    "AL": "Alabama", "AK": "Alaska", "AZ": "Arizona", "AR": "Arkansas", "CA": "California",
    "CO": "Colorado", "CT": "Connecticut", "DE": "Delaware", "DC": "District of Columbia",
    "FL": "Florida", "GA": "Georgia", "HI": "Hawaii", "ID": "Idaho", "IL": "Illinois",
    "IN": "Indiana", "IA": "Iowa", "KS": "Kansas", "KY": "Kentucky", "LA": "Louisiana",
    "ME": "Maine", "MD": "Maryland", "MA": "Massachusetts", "MI": "Michigan", "MN": "Minnesota",
    "MS": "Mississippi", "MO": "Missouri", "MT": "Montana", "NE": "Nebraska", "NV": "Nevada",
    "NH": "New Hampshire", "NJ": "New Jersey", "NM": "New Mexico", "NY": "New York",
    "NC": "North Carolina", "ND": "North Dakota", "OH": "Ohio", "OK": "Oklahoma", "OR": "Oregon",
    "PA": "Pennsylvania", "RI": "Rhode Island", "SC": "South Carolina", "SD": "South Dakota",
    "TN": "Tennessee", "TX": "Texas", "UT": "Utah", "VT": "Vermont", "VA": "Virginia",
    "WA": "Washington", "WV": "West Virginia", "WI": "Wisconsin", "WY": "Wyoming",
}
