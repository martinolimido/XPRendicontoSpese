package com.webobjects.foundation;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamException;
import java.io.ObjectStreamField;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * WebObjects adapter: named zones use the running JDK's timezone database; explicit
 * NSData uses the legacy embedded rules (32-bit TZif block). Update the JDK to
 * update named-zone rules. New serialized payloads tag their rule source; old
 * payloads matching the bundled database migrate to JDK rules on read.
 */
public class NSTimeZone extends TimeZone implements NSCoding {
    /** @deprecated */
    @Deprecated
    public static final String SystemTimeZoneDidChangeNotification = "NSSystemTimeZoneDidChangeNotification";
    public static final Class _CLASS = _NSUtilitiesExtra._classWithFullySpecifiedNamePrime("com.webobjects.foundation.NSTimeZone");

    private static final byte[] JDK_DATA = "NSTimeZone:JDK:1".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] CUSTOM_DATA = "NSTimeZone:DATA:1:".getBytes(StandardCharsets.US_ASCII);
    private static final DateTimeFormatter ABBREVIATION = DateTimeFormatter.ofPattern("z", Locale.US);
    // Only named factory instances use JDK rules. Explicit NSData always remains authoritative.
    private transient ZoneId _jdkZone;
    private transient TimeZone _jdkTimeZone;

    static final long serialVersionUID = -3697199310879546788L;
    private static NSDictionary<String, String> __abbreviations;
    private static NSDictionary __aliases;
    private static NSTimeZone __defaultTimeZone;
    private static NSTimeZone __gmt;
    private static NSSet __knownTimeZoneNames;
    private static final NSMutableDictionary __knownTimeZones = new NSMutableDictionary();
    private static final __NSLocalTimeZone __localTimeZone = new __NSLocalTimeZone();
    private static final NSMutableDictionary __namesDataTable = new NSMutableDictionary(200);
    private static NSTimeZone __systemTimeZone;
    private static final __NSTZPeriodComparator __tzPeriodComparator = new __NSTZPeriodComparator();
    protected NSData _data = null;
    protected transient int _hashCode = 0;
    protected transient volatile boolean _initialized = false;
    protected String _name = null;
    protected transient int _rawOffset = 0;
    protected transient NSMutableArray<__NSTZPeriod> _timeZonePeriods = null;
    protected transient int _timeZonePeriodsCount = 0;
    protected transient boolean _useDaylightTime = false;
    private static final ObjectStreamField[] serialPersistentFields;

    public NSTimeZone() {
    }

    protected NSTimeZone(String aName, NSData aData) {
        if (aName != null && aData != null) {
            this._data = aData;
            this._name = aName;
        } else {
            throw new IllegalArgumentException("Both parameters must be non-null");
        }
    }

    private static int __bSearchTZPeriods(NSMutableArray<__NSTZPeriod> tzPeriods, int count, double time) {
        int low = 0;
        int high = count;
        while (low < high) {
            int middle = low + (high - low) / 2;
            if (tzPeriods.objectAtIndex(middle)._startTime <= time) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }

    private static NSTimeZone __concoctFixedTimeZone(int seconds, String abbr, int isDST) {
        byte[] abbreviation = abbr.getBytes(StandardCharsets.UTF_8);
        byte[] dataBytes = new byte[50 + abbreviation.length + 1];
        __entzcode(1, dataBytes, 36);
        __entzcode(abbreviation.length + 1, dataBytes, 40);
        __entzcode(seconds, dataBytes, 44);
        dataBytes[48] = (byte) (isDST > 0 ? 1 : 0);
        System.arraycopy(abbreviation, 0, dataBytes, 50, abbreviation.length);
        return timeZoneWithNameAndData(abbr, new NSData(dataBytes));
    }

    private static int __detzcode(byte[] buffer, int offset) {
        int result = (buffer[offset + 0] & 128) > 0 ? -1 : 0;
        result = result << 8 | buffer[offset + 0] & 255;
        result = result << 8 | buffer[offset + 1] & 255;
        result = result << 8 | buffer[offset + 2] & 255;
        result = result << 8 | buffer[offset + 3] & 255;
        return result;
    }

    private static void __entzcode(int value, byte[] buffer, int offset) {
        buffer[offset + 0] = (byte) (value >> 24 & 255);
        buffer[offset + 1] = (byte) (value >> 16 & 255);
        buffer[offset + 2] = (byte) (value >> 8 & 255);
        buffer[offset + 3] = (byte) (value >> 0 & 255);
    }

    private static void __initTimeZoneVariables() {
        InputStream abbrTable = NSTimeZone.class.getClassLoader().getResourceAsStream("com/webobjects/foundation/TimeZoneInfo/Abbreviations.table");
        if (abbrTable == null) {
            throw new IllegalStateException("Unable to load timezone abbreviations table, \"com/webobjects/foundation/TimeZoneInfo/Abbreviations.table\".");
        } else {
            try (InputStream input = abbrTable) {
                NSData abbrData = new NSData(input, 9932);
                if (abbrData.length() <= 0) {
                    __abbreviations = NSDictionary.emptyDictionary();
                } else {
                    Object plistObject = NSPropertyListSerialization.propertyListFromData(abbrData, "UTF8");
                    if (plistObject != null && plistObject instanceof NSDictionary && ((NSDictionary) plistObject).count() > 0) {
                        __abbreviations = (NSDictionary) plistObject;
                    } else {
                        __abbreviations = NSDictionary.emptyDictionary();
                    }
                }
            } catch (IOException e) {
                throw new NSForwardException(e, "Unable to parse data from timezone abbreviations table, \"com/webobjects/foundation/TimeZoneInfo/Abbreviations.table\".");
            }

            InputStream aliasTable = _CLASS.getClassLoader().getResourceAsStream("com/webobjects/foundation/TimeZoneInfo/Aliases.table");
            if (aliasTable == null) {
                throw new IllegalStateException("Unable to load timezone aliases table, \"com/webobjects/foundation/TimeZoneInfo/Aliases.table\".");
            } else {
                try (InputStream input = aliasTable) {
                    NSData aliasData = new NSData(input, 3092);
                    if (aliasData.length() <= 0) {
                        __aliases = NSDictionary.emptyDictionary();
                    } else {
                        Object plistObject = NSPropertyListSerialization.propertyListFromData(aliasData, "UTF8");
                        if (plistObject != null && plistObject instanceof NSDictionary && ((NSDictionary) plistObject).count() > 0) {
                            __aliases = (NSDictionary) plistObject;
                        } else {
                            __aliases = NSDictionary.emptyDictionary();
                        }
                    }
                } catch (IOException e) {
                    throw new NSForwardException(e, "Unable to parse data from aliases table, \"com/webobjects/foundation/TimeZoneInfo/Aliases.table\".");
                }

                NSMutableSet knownTimeZoneNames = new NSMutableSet(__abbreviations.count() + __aliases.count() + __namesDataTable.count());
                knownTimeZoneNames.addObjectsFromArray(__abbreviations.allKeys());
                knownTimeZoneNames.addObjectsFromArray(__aliases.allKeys());
                for (String id : TimeZone.getAvailableIDs()) {
                    knownTimeZoneNames.addObject(id);
                }
                __knownTimeZoneNames = knownTimeZoneNames;
                __gmt = timeZoneWithName("GMT", true);
            }
        }
    }

    private static void __loadZipEntriesFromZoneArchive() {
        InputStream stream = NSTimeZone.class.getResourceAsStream("TimeZoneInfo/zoneinfo.zip");
        if (stream == null) {
            throw new IllegalStateException("Unable to load TimeZoneInfo/zoneinfo.zip");
        }
        try (ZipInputStream zip = new ZipInputStream(stream)) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null;) {
                if (!entry.isDirectory()) {
                    // Streaming ZIP entries may not declare their size until fully read.
                    byte[] bytes = zip.readAllBytes();
                    if (bytes.length == 0) {
                        throw new IllegalStateException("Empty timezone entry: " + entry.getName());
                    }
                    if (bytes.length >= 44 && bytes[0] == 'T' && bytes[1] == 'Z'
                            && bytes[2] == 'i' && bytes[3] == 'f') {
                        __namesDataTable.setObjectForKey(new NSData(bytes), entry.getName());
                    }
                }
            }
        } catch (IOException e) {
            throw NSForwardException._runtimeExceptionForThrowable(e);
        }
        __namesDataTable.removeObjectForKey("Factory");
        if (__namesDataTable.count() == 0) {
            throw new IllegalStateException("No timezone entries in TimeZoneInfo/zoneinfo.zip");
        }
    }

    private static synchronized NSTimeZone __lookupOrCreateTimeZone(String aName) {
        NSTimeZone result = (NSTimeZone) __knownTimeZones.objectForKey(aName);
        if (result != null) {
            return result;
        }
        TimeZone zone = TimeZone.getTimeZone(aName);
        if ("GMT".equals(zone.getID()) && !"GMT".equals(aName)) {
            return null; // Reject the JDK's silent fallback for unknown IDs.
        }
        NSData data = (NSData) __namesDataTable.objectForKey(aName);
        if (data == null) {
            // Compatibility payload for data(); calculations and new archives use the JDK ID.
            data = __concoctFixedTimeZone(zone.getRawOffset() / 1000, aName, 0).data();
        }
        result = new NSTimeZone(aName, data);
        result._jdkTimeZone = zone;
        // ZoneOffset supports at most 18h; legacy GMT IDs can reach 23:59.
        if (Math.abs((long) zone.getRawOffset()) <= 18L * 3600000) {
            result._jdkZone = zone.toZoneId();
        }
        __knownTimeZones.setObjectForKey(result, aName);
        return result;
    }

    /** New archives explicitly record the source, including custom data identical to bundled data. */
    private NSData encodedData() {
        if (_jdkTimeZone != null) {
            return new NSData(JDK_DATA);
        }
        byte[] raw = _data.bytes();
        byte[] encoded = Arrays.copyOf(CUSTOM_DATA, CUSTOM_DATA.length + raw.length);
        System.arraycopy(raw, 0, encoded, CUSTOM_DATA.length, raw.length);
        return new NSData(encoded);
    }

    private static NSTimeZone restore(String name, NSData data) {
        byte[] bytes = data.bytes();
        if (Arrays.equals(bytes, JDK_DATA)) {
            NSTimeZone zone = timeZoneWithName(name, false);
            if (zone == null) throw new IllegalArgumentException("Unknown JDK timezone: " + name);
            return zone;
        }
        if (bytes.length >= CUSTOM_DATA.length
                && Arrays.equals(Arrays.copyOf(bytes, CUSTOM_DATA.length), CUSTOM_DATA)) {
            return timeZoneWithNameAndData(name,
                    new NSData(Arrays.copyOfRange(bytes, CUSTOM_DATA.length, bytes.length)));
        }
        // Old archives have no source marker: only recognized bundled payloads migrate.
        NSTimeZone standard = timeZoneWithName(name, false);
        if (standard != null && data.equals(standard.data())) {
            return standard;
        }
        return timeZoneWithNameAndData(name, data);
    }

    private static NSMutableArray<__NSTZPeriod> __parseTimeZoneData(NSData aData) {
        byte[] p = aData.bytes();
        int pidx = 0;
        int len = p.length;
        double distantTime = (double) NSTimestamp.DistantPast.getTime() / (double) 1000.0F;
        NSMutableArray<__NSTZPeriod> tzpp = null;
        if (len >= 44) {
            pidx += 20;
            pidx += 4;
            pidx += 4;
            pidx += 4;
            int timecnt = __detzcode(p, pidx);
            pidx += 4;
            int typecnt = __detzcode(p, pidx);
            pidx += 4;
            int charcnt = __detzcode(p, pidx);
            pidx += 4;
            if (typecnt > 0 && timecnt >= 0 && charcnt >= 0 && len - 44L >= 5L * timecnt + 6L * typecnt + charcnt) {
                int cnt = timecnt > 0 ? timecnt : 1;
                tzpp = new NSMutableArray<>(cnt);
                String[] abbrs = new String[charcnt + 1];
                int timep = pidx;
                int typep = pidx + 4 * timecnt;
                int ttisp = typep + timecnt;
                int charp = ttisp + 6 * typecnt;

                for (int idx = 0; idx < cnt; ++idx) {
                    __NSTZPeriod tzp = new __NSTZPeriod();
                    tzpp.addObject(tzp);
                    tzp._startTime = timecnt > 0 ? (double) __detzcode(p, timep) : distantTime;
                    timep += 4;
                    int type = timecnt > 0 ? p[typep++] & 0xff : 0;
                    if (typecnt <= type) {
                        tzpp = null;
                        break;
                    }

                    tzp._offset = __detzcode(p, ttisp + 6 * type);
                    byte dst = p[ttisp + 6 * type + 4];
                    if (dst != 0 && dst != 1) {
                        tzpp = null;
                        break;
                    }

                    tzp._isdst = dst > 0 ? 1 : 0;
                    int abbridx = p[ttisp + 6 * type + 5] & 0xff;
                    if (abbridx >= charcnt) {
                        tzpp = null;
                        break;
                    }

                    if (abbrs[abbridx] == null) {
                        int i;
                        for (i = 0; i + abbridx < charcnt && p[i + charp + abbridx] != 0; ++i) {
                        }

                        if (i + abbridx == charcnt) {
                            throw new IllegalArgumentException("Unterminated timezone abbreviation");
                        }
                        abbrs[abbridx] = new String(p, charp + abbridx, i, StandardCharsets.UTF_8);
                    }

                    tzp._abbreviation = abbrs[abbridx];
                }

                if (tzpp != null) {
                    try {
                        tzpp.sortUsingComparator(__tzPeriodComparator);
                    } catch (NSComparator.ComparisonException e) {
                        throw NSForwardException._runtimeExceptionForThrowable(e);
                    }
                }
            }
        }

        if (tzpp == null || tzpp.count() == 0) {
            throw new IllegalArgumentException("Invalid timezone data");
        }
        return tzpp;
    }

    private static String __replacementTimeZoneNameForName(String aName, boolean tryAbbreviation) {
        String abbrName = null;
        String aliasName = null;
        String result = null;
        if (tryAbbreviation) {
            abbrName = aName == null ? null : (String) __abbreviations.objectForKey(aName);
        }

        aliasName = abbrName == null && aName != null ? (String) __aliases.objectForKey(aName) : null;
        if (abbrName == null) {
            result = aliasName == null ? aName : aliasName;
        } else {
            result = abbrName;
        }

        return result;
    }

    public static NSDictionary<String, String> abbreviationDictionary() {
        return __abbreviations;
    }

    public Class classForCoder() {
        return _CLASS;
    }

    public Object clone() {
        return this;
    }

    public static Object decodeObject(NSCoder aDecoder) {
        Object name = aDecoder.decodeObject();
        Object data = aDecoder.decodeObject();
        if (!(name instanceof String) || !(data instanceof NSData)) {
            throw new IllegalStateException("Unable to decode timezone");
        }
        return restore((String) name, (NSData) data);
    }

    public static synchronized NSTimeZone defaultTimeZone() {
        if (__defaultTimeZone == null) {
            __defaultTimeZone = systemTimeZone();
        }

        return __defaultTimeZone;
    }

    public static String[] getAvailableIDs() {
        NSArray kTZNArray = __knownTimeZoneNames.allObjects();
        int count = kTZNArray.count();
        String[] availableIDs = new String[count];

        for (int i = 0; i < count; ++i) {
            availableIDs[i] = (String) kTZNArray.objectAtIndex(i);
        }

        return availableIDs;
    }

    public static NSTimeZone getGMT() {
        return __gmt;
    }

    public static TimeZone getDefault() {
        return defaultTimeZone();
    }

    public static NSArray knownTimeZoneNames() {
        return __knownTimeZoneNames.allObjects();
    }

    /** @deprecated */
    @Deprecated
    public static NSTimeZone localTimeZone() {
        return __localTimeZone;
    }

    /** @deprecated */
    @Deprecated
    public static synchronized void resetSystemTimeZone() {
        NSNotificationCenter.defaultCenter().postNotification("NSSystemTimeZoneDidChangeNotification", (Object) null, (NSDictionary) null);
        __systemTimeZone = null;
    }

    public static synchronized void setDefault(TimeZone aTZ) {
        if (aTZ instanceof NSTimeZone) {
            setDefaultTimeZone((NSTimeZone) aTZ);
        } else {
            setDefaultTimeZone(_nstimeZoneWithTimeZone(aTZ));
        }

    }

    public static synchronized void setDefaultTimeZone(NSTimeZone aTZ) {
        if (aTZ instanceof __NSLocalTimeZone) {
            throw new IllegalArgumentException("Cannot set default timezone to a localTimeZone object");
        } else {
            __defaultTimeZone = aTZ;
        }
    }

    public void setID(String anID) {
        throw new IllegalStateException(_CLASS.getName() + " objects are not mutable.");
    }

    public void setRawOffset(int offsetMillis) {
        throw new IllegalStateException(_CLASS.getName() + " objects are not mutable.");
    }

    public static synchronized NSTimeZone systemTimeZone() {
        if (__systemTimeZone == null) {

            String javaTimeZoneName = TimeZone.getDefault().getID();

            if (javaTimeZoneName == null || javaTimeZoneName.length() == 0) {
                javaTimeZoneName = TimeZone.getDefault().getID();

                if (javaTimeZoneName == null || javaTimeZoneName.length() == 0) {
                    __systemTimeZone = __gmt;
                    NSLog.err.appendln(
                            "Couldn't find the system timezone (no java default). Using GMT.");
                }
            }

            __systemTimeZone = timeZoneWithName(javaTimeZoneName, true);

            if (__systemTimeZone == null) {
                __systemTimeZone = __gmt;
            }
        }

        return __systemTimeZone;
    }

    public static synchronized NSTimeZone timeZoneForSecondsFromGMT(int secondsOffsetFromGMT) {
        // Preserve the legacy rounding to the nearest minute, including negative offsets.
        long minutes = (Math.abs((long) secondsOffsetFromGMT) + 30) / 60;
        if (minutes > 23 * 60 + 59) {
            throw new IllegalArgumentException("GMT offset must be less than 24 hours");
        }
        if (minutes == 0) {
            return __gmt;
        }
        int sign = secondsOffsetFromGMT < 0 ? -1 : 1;
        if (minutes % 60 == 0 && minutes <= 12 * 60) {
            return timeZoneWithName("Etc/GMT" + (sign > 0 ? "-" : "+") + minutes / 60, false);
        }
        String name = String.format(Locale.ROOT, "GMT%s%02d:%02d",
                sign > 0 ? "+" : "-", minutes / 60, minutes % 60);
        return __lookupOrCreateTimeZone(name);
    }

    public static synchronized NSTimeZone timeZoneWithName(String aName, boolean tryAbbreviation) {
        NSTimeZone result = null;
        if (aName == null) {
            throw new IllegalArgumentException("String parameter must be non-null");
        } else {
            String tzName = __replacementTimeZoneNameForName(aName, tryAbbreviation);
            if (tzName == null) {
                NSLog.debug.appendln("Cannot find NSTimeZone with name " + aName);
                return null;
            } else {
                result = __lookupOrCreateTimeZone(tzName);
                return result;
            }
        }
    }

    public static synchronized NSTimeZone timeZoneWithNameAndData(String aName, NSData aData) {
        NSTimeZone result = null;
        if (aName != null && aData != null) {
            String tzName = __replacementTimeZoneNameForName(aName, false);
            result = new NSTimeZone(tzName, aData);
            return result;
        } else {
            throw new IllegalArgumentException("Both parameters must be non-null");
        }
    }

    public static NSTimeZone _nstimeZoneWithTimeZone(TimeZone aZone) {
        NSTimeZone result = null;
        if (aZone instanceof NSTimeZone) {
            result = (NSTimeZone) aZone;
        } else {
            result = timeZoneWithName(aZone.getID(), true);
            if (result == null) {
                result = timeZoneForSecondsFromGMT(aZone.getRawOffset() / 1000);
                if (result == null) {
                    throw new IllegalArgumentException("Can not construct an NSTimeZone for zone: " + aZone.toString());
                }
            }
        }

        return result;
    }

    private synchronized void _initialize() {
        if (!this._initialized) {
            if (_jdkTimeZone != null) {
                _initialized = true;
                return;
            }
            this._timeZonePeriods = __parseTimeZoneData(this._data);
            this._timeZonePeriodsCount = this._timeZonePeriods.count();

            for (int i = this._timeZonePeriodsCount - 1; i >= 0; --i) {
                if (((__NSTZPeriod) this._timeZonePeriods.objectAtIndex(i))._isdst > 0) {
                    this._useDaylightTime = true;
                    break;
                }
            }

            // Raw offset excludes daylight saving; use the latest standard period.
            for (int i = this._timeZonePeriodsCount - 1; i >= 0; --i) {
                __NSTZPeriod period = this._timeZonePeriods.objectAtIndex(i);
                if (period._isdst == 0 || i == 0) {
                    this._rawOffset = period._offset * 1000;
                    break;
                }
            }

            this._initialized = true;
        }

    }

    public String abbreviation() {
        return this.abbreviationForTimestamp(new NSTimestamp());
    }

    public String abbreviationForTimestamp(NSTimestamp aTimestamp) {
        if (_jdkTimeZone != null) {
            return _jdkZone != null
                    ? ABBREVIATION.format(Instant.ofEpochMilli(aTimestamp.getTime()).atZone(_jdkZone))
                    : _jdkTimeZone.getID();
        }
        String result = null;
        if (!this._initialized) {
            this._initialize();
        }

        int idx = __bSearchTZPeriods(this._timeZonePeriods, this._timeZonePeriodsCount, (double) (Math.floorDiv(aTimestamp.getTime(), 1000L)));
        if (this._timeZonePeriodsCount < idx) {
            idx = this._timeZonePeriodsCount;
        } else if (idx == 0) {
            idx = 1;
        }

        result = ((__NSTZPeriod) this._timeZonePeriods.objectAtIndex(idx - 1))._abbreviation;
        return result;
    }

    /**
     * Returns the embedded compatibility payload, not an export of the JDK rules.
     * Passing it to timeZoneWithNameAndData deliberately creates an embedded zone.
     */
    public NSData data() {
        return this._data;
    }

    public void encodeWithCoder(NSCoder aCoder) {
        aCoder.encodeObject(this._name);
        aCoder.encodeObject(encodedData());
    }

    public boolean equals(Object anObject) {
        if (this == anObject) return true;
        if (!(anObject instanceof NSTimeZone)) return false;
        NSTimeZone other = (NSTimeZone) anObject;
        if (other instanceof __NSLocalTimeZone) return other.equals(this);
        if (_jdkTimeZone != null || other._jdkTimeZone != null) {
            return _jdkTimeZone != null && other._jdkTimeZone != null && _name.equals(other._name);
        }
        return _data.equals(other.data());
    }

    public String getDisplayName(boolean inDaylightSavingTime, int aTZStyle, Locale aLocale) {
        return _jdkTimeZone != null ? _jdkTimeZone.getDisplayName(inDaylightSavingTime, aTZStyle, aLocale)
                : this._name;
    }

    public String getID() {
        return this._name;
    }

    public int getOffset(int anEra, int aYear, int aMonth, int aDayOfMonth, int aDayOfWeek, int milliseconds) {
        if (_jdkTimeZone != null) {
            return _jdkTimeZone.getOffset(anEra, aYear, aMonth, aDayOfMonth, aDayOfWeek, milliseconds);
        }
        if (milliseconds < 0 || milliseconds >= 86400000 || aDayOfWeek < 1 || aDayOfWeek > 7) {
            throw new IllegalArgumentException("Invalid time of day or day of week");
        }
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.setLenient(false);
        cal.clear();
        cal.set(0, anEra);
        cal.set(aYear, aMonth, aDayOfMonth);
        cal.set(7, aDayOfWeek);
        cal.set(14, milliseconds % 1000);
        int timeUnits = milliseconds / 1000;
        cal.set(13, timeUnits % 60);
        timeUnits /= 60;
        cal.set(12, timeUnits % 60);
        timeUnits /= 60;
        if (timeUnits > 23) {
            throw new IllegalArgumentException("too many milliseconds for a single day" + milliseconds);
        } else {
            cal.set(11, timeUnits);
            return this.secondsFromGMTForTimestamp(new NSTimestamp(cal.getTimeInMillis() - getRawOffset())) * 1000;
        }
    }

    @Override
    public int getOffset(long date) {
        return secondsFromGMTForOffsetInSeconds(Math.floorDiv(date, 1000L)) * 1000;
    }

    int getOffset(NSTimestamp ts) {
        return this.secondsFromGMTForTimestamp(ts) * 1000;
    }

    public int getRawOffset() {
        if (_jdkTimeZone != null) {
            return _jdkZone != null
                    ? _jdkZone.getRules().getStandardOffset(Instant.now()).getTotalSeconds() * 1000
                    : _jdkTimeZone.getRawOffset();
        }
        if (!this._initialized) {
            this._initialize();
        }

        return this._rawOffset;
    }

    public synchronized int hashCode() {
        if (this._hashCode == 0) {
            this._hashCode = _jdkTimeZone != null ? _name.hashCode() : this._data.hashCode();
        }

        return this._hashCode;
    }

    public boolean hasSameRules(TimeZone aTZ) {
        if (_jdkTimeZone != null && aTZ instanceof NSTimeZone) {
            NSTimeZone other = (NSTimeZone) aTZ;
            if (_jdkZone != null && other._jdkZone != null) {
                return _jdkZone.getRules().equals(other._jdkZone.getRules());
            }
        }
        return this.equals(aTZ);
    }

    public boolean inDaylightTime(Date aDate) {
        return this.isDaylightSavingTimeForTimestamp(new NSTimestamp(aDate));
    }

    public boolean isDaylightSavingTime() {
        return this.isDaylightSavingTimeForTimestamp(new NSTimestamp());
    }

    public boolean isDaylightSavingTimeForTimestamp(NSTimestamp aTimestamp) {
        if (_jdkTimeZone != null) {
            return _jdkZone != null && _jdkZone.getRules().isDaylightSavings(
                    Instant.ofEpochMilli(aTimestamp.getTime()));
        }
        boolean result = false;
        if (!this._initialized) {
            this._initialize();
        }

        int idx = __bSearchTZPeriods(this._timeZonePeriods, this._timeZonePeriodsCount, (double) (Math.floorDiv(aTimestamp.getTime(), 1000L)));
        if (this._timeZonePeriodsCount < idx) {
            idx = this._timeZonePeriodsCount;
        } else if (idx == 0) {
            idx = 1;
        }

        result = ((__NSTZPeriod) this._timeZonePeriods.objectAtIndex(idx - 1))._isdst != 0;
        return result;
    }

    /** @deprecated */
    @Deprecated
    public boolean isEqualToTimeZone(NSTimeZone aTimeZone) {
        return this.equals(aTimeZone);
    }

    /** @deprecated */
    @Deprecated
    public String name() {
        return this.getID();
    }

    public int secondsFromGMT() {
        int result = this.secondsFromGMTForTimestamp(new NSTimestamp());
        return result;
    }

    public int secondsFromGMTForTimestamp(NSTimestamp aTimestamp) {
        return this.secondsFromGMTForOffsetInSeconds(Math.floorDiv(aTimestamp.getTime(), 1000L));
    }

    int secondsFromGMTForOffsetInSeconds(long offset) {
        if (_jdkTimeZone != null) {
            return _jdkZone != null ? _jdkZone.getRules().getOffset(Instant.ofEpochSecond(offset)).getTotalSeconds()
                    : _jdkTimeZone.getRawOffset() / 1000;
        }
        int result = 0;
        if (!this._initialized) {
            this._initialize();
        }

        int idx = __bSearchTZPeriods(this._timeZonePeriods, this._timeZonePeriodsCount, (double) offset);
        if (this._timeZonePeriodsCount < idx) {
            idx = this._timeZonePeriodsCount;
        } else if (idx == 0) {
            idx = 1;
        }

        result = ((__NSTZPeriod) this._timeZonePeriods.objectAtIndex(idx - 1))._offset;
        return result;
    }

    public String toString() {
        if (!this._initialized) {
            this._initialize();
        }

        return this._name + " (" + this.abbreviation() + ") offset " + this.secondsFromGMT() + (this.isDaylightSavingTime() ? " (Daylight)" : "");
    }

    @Override
    public int getDSTSavings() {
        return _jdkTimeZone != null ? _jdkTimeZone.getDSTSavings() : super.getDSTSavings();
    }

    public boolean useDaylightTime() {
        if (_jdkTimeZone != null) return _jdkTimeZone.useDaylightTime();
        if (!this._initialized) {
            this._initialize();
        }

        return this._useDaylightTime;
    }

    private void writeObject(ObjectOutputStream s) throws IOException {
        ObjectOutputStream.PutField fields = s.putFields();
        synchronized (this) {
            if (this instanceof __NSLocalTimeZone) {
                fields.put("name", (Object) null);
                fields.put("timeZoneData", (Object) null);
            } else {
                fields.put("name", this._name);
                fields.put("timeZoneData", encodedData());
            }
        }

        s.writeFields();
    }

    private void readObject(ObjectInputStream s) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField fields = null;
        fields = s.readFields();
        this._name = (String) fields.get("name", (Object) null);
        this._data = (NSData) fields.get("timeZoneData", (Object) null);
    }

    protected Object readResolve() throws ObjectStreamException {
        if (_name != null && _data != null) {
            return restore(_name, _data);
        }
        return this;
    }

    static {
        try {
            __loadZipEntriesFromZoneArchive();
        } catch (Throwable e) {
            System.err.println("Exception encountered while loading zoneinfo from archive during NSTimeZone class initialization: " + e.getMessage());
            e.printStackTrace(System.err);
        }

        try {
            __initTimeZoneVariables();
        } catch (Throwable e) {
            System.err.println("Exception encountered while initializing NSTimeZone class: " + e.getMessage());
            e.printStackTrace(System.err);
        }

        serialPersistentFields = new ObjectStreamField[] { new ObjectStreamField("name", _NSUtilities._StringClass), new ObjectStreamField("timeZoneData", NSData._CLASS) };
    }

    protected static class __NSTZPeriod {
        protected String _abbreviation;
        protected int _isdst;
        protected int _offset;
        protected double _startTime;

        protected __NSTZPeriod() {
        }

        protected boolean before(__NSTZPeriod aNSTZP) {
            boolean result = false;
            if (this._startTime < aNSTZP._startTime) {
                result = true;
            }

            return result;
        }

        protected boolean equals(__NSTZPeriod aNSTZP) {
            boolean result = false;
            if (this._startTime == aNSTZP._startTime) {
                result = true;
            }

            return result;
        }
    }

    protected static class __NSTZPeriodComparator extends NSComparator {
        protected boolean _ascending;

        public __NSTZPeriodComparator() {
            this(true);
        }

        public __NSTZPeriodComparator(boolean ascending) {
            this._ascending = ascending;
        }

        public int compare(Object object1, Object object2) throws NSComparator.ComparisonException {
            if (object1 != null && object2 != null && object1 instanceof __NSTZPeriod && object2 instanceof __NSTZPeriod) {
                if (object1 != object2 && !((__NSTZPeriod) object1).equals((__NSTZPeriod) object2)) {
                    if (((__NSTZPeriod) object1).before((__NSTZPeriod) object2)) {
                        return this._ascending ? -1 : 1;
                    } else {
                        return this._ascending ? 1 : -1;
                    }
                } else {
                    return 0;
                }
            } else {
                throw new NSComparator.ComparisonException("Unable to compare objects.  Objects should be instance of class __NSTZPeriod.  Comparison was made with " + object1 + " and " + object2 + ".");
            }
        }
    }
}
