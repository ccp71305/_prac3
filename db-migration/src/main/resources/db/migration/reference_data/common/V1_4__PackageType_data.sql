/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

/*Data for the tables `PackageType`, `PackageTypeXref` */

INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(1, "Aerosol", "Aerosol", "null", "AE" , "null" , "AE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(1, 1,"BKREF", "1", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(2, 1,"SIREF", "1", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(2, "Ammo Pack", "Ammo Pack", "Ammo Pack", "null" , "AMM" , "AMM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(3, 2,"BKREF", "6", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(4, 2,"SIREF", "2", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(3, "Ampoule", "Ampoule", "null", "null" , "AMP" , "AMP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(5, 3,"BKREF", "4", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(4, "Ampoule, non-protected", "Ampoule, non-protected", "null", "AM" , "null" , "AM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(6, 4,"BKREF", "2", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(7, 4,"SIREF", "3", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(5, "Ampoule, protected", "Ampoule, protected", "null", "AP" , "null" , "AP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(8, 5,"BKREF", "3", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(9, 5,"SIREF", "4", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(6, "Atomizer", "Atomizer", "null", "AT" , "null" , "AT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(10, 6,"BKREF", "5", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(11, 6,"SIREF", "5", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(7, "Attachment", "Attachment", "null", "null" , "ATH" , "ATH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(12, 7,"BKREF", "7", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(8, "Bag", "Bag", "A receptacle made of flexible material with an open or closed top.", "BG" , "BAG" , "BG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(13, 8,"BKREF", "8", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(14, 8,"SIREF", "6", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(9, "Bag, flexible container", "Bag, flexible container", "null", "FX" , "null" , "FX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(15, 9,"BKREF", "9", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(16, 9,"SIREF", "405", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(10, "Bag, gunny", "Bag, gunny", "A sack made of gunny or burlap, used for transporting coarse commodities, such as grains, potatoes, and other agricultural products.", "GY" , "null" , "GY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(17, 10,"BKREF", "453", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(18, 10,"SIREF", "441", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(11, "Bag, jumbo", "Bag, jumbo", "A flexible containment bag, widely used for storage, transportation and handling of powder, flake or granular materials. Typically constructed from woven polypropylene (PP) fabric in the form of cubic bags.", "JB" , "null" , "JB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(19, 11,"BKREF", "454", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(20, 11,"SIREF", "442", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(12, "Bag, large", "Bag, large", "null", "ZB" , "null" , "ZB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(21, 12,"BKREF", "10", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(22, 12,"SIREF", "7", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(13, "Bag, liner, dry", "Bag, liner, dry", "A plastic liner used in container designed for the carriage of dry free-flowing material.", "null" , "SBC" , "SBC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(23, 13,"BKREF", "11", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(24, 13,"SIREF", "258", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(14, "Bag, liner, liquid", "Bag, liner, liquid", "A rubber liner used in a standard container for liquid material.", "null" , "FLX" , "FLX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(25, 14,"BKREF", "12", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(26, 14,"SIREF", "259", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(15, "Bag, multiply", "Bag, multiply", "null", "MB" , "null" , "MB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(27, 15,"BKREF", "13", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(28, 15,"SIREF", "271", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(16, "Bag, paper", "Bag, paper", "null", "5M" , "null" , "5M" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(29, 16,"BKREF", "14", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(30, 16,"SIREF", "8", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(17, "Bag, paper, multi-wall", "Bag, paper, multi-wall", "null", "XJ" , "null" , "XJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(31, 17,"BKREF", "15", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(32, 17,"SIREF", "9", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(18, "Bag, paper, multi-wall, water resistant", "Bag, paper, mwall, wtr resist", "null", "XK" , "null" , "XK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(33, 18,"BKREF", "16", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(34, 18,"SIREF", "10", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(19, "Bag, paper, multi-wall, water resistant, IMDG", "Bag, paper, mwall, wtr resist, IMDG", "null", "5M2" , "null" , "5M2" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(35, 19,"BKREF", "490", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(36, 19,"SIREF", "482", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(20, "Bag, plastic", "Bag, plastic", "null", "EC" , "null" , "EC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(37, 20,"BKREF", "17", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(38, 20,"SIREF", "11", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(21, "Bag, plastics film", "Bag, plastics film", "null", "XD" , "null" , "XD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(39, 21,"BKREF", "18", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(40, 21,"SIREF", "12", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(22, "Bag, polybag", "Bag, polybag", "A type of plastic bag, typically used to wrap promotional pieces, publications, product samples, and/or catalogues.", "44" , "null" , "44" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(41, 22,"BKREF", "455", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(42, 22,"SIREF", "443", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(23, "Bag, super bulk", "Bag, super bulk", "A cloth plastic or paper based bag having the dimensions of the pallet on which it is constructed.", "43" , "BKG" , "43" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(43, 23,"BKREF", "19", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(44, 23,"SIREF", "392", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(45, 23,"SIREF", "70", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(24, "Bag, textile", "Bag, textile", "null", "5L" , "null" , "5L" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(46, 24,"BKREF", "20", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(47, 24,"SIREF", "13", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(25, "Bag, textile, sift proof", "Bag, textile, sift proof", "null", "XG" , "null" , "XG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(48, 25,"BKREF", "21", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(49, 25,"SIREF", "14", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(26, "Bag, textile, water resistant", "Bag, textile, water resistant", "null", "XH" , "null" , "XH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(50, 26,"BKREF", "22", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(51, 26,"SIREF", "15", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(27, "Bag, textile, without inner coat/liner", "Bag, textile, wout coat, liner", "null", "XF" , "null" , "XF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(52, 27,"BKREF", "23", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(53, 27,"SIREF", "16", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(28, "Bag, tote", "Bag, tote", "A capacious bag or basket.", "TT" , "null" , "TT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(54, 28,"BKREF", "456", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(55, 28,"SIREF", "444", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(29, "Bag, woven plastic", "Bag, woven plastic", "null", "5H" , "null" , "5H" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(56, 29,"BKREF", "24", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(57, 29,"SIREF", "17", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(30, "Bag, woven plastic, sift proof", "Bag, woven plastic, sift proof", "null", "XB" , "null" , "XB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(58, 30,"BKREF", "25", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(59, 30,"SIREF", "18", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(31, "Bag, woven plastic, water resistant", "Bag, woven plastic, water resistant", "null", "XC" , "null" , "XC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(60, 31,"BKREF", "26", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(61, 31,"SIREF", "19", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(32, "Bag, woven plastic, without inner coat/liner", "Bag, woven plstc, wout coat, liner", "null", "XA" , "null" , "XA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(62, 32,"BKREF", "27", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(63, 32,"SIREF", "20", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(33, "Bale, compressed", "Bale, compressed", "null", "BL" , "BAL" , "BL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(64, 33,"BKREF", "28", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(65, 33,"BKREF", "30", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(66, 33,"SIREF", "22", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(67, 33,"SIREF", "21", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(34, "Bale, non-compressed", "Bale, non-compressed", "null", "BN" , "null" , "BN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(68, 34,"BKREF", "29", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(69, 34,"SIREF", "23", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(35, "Ball", "Ball", "A spherical containment vessel for retaining substances or articles.", "AL" , "null" , "AL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(70, 35,"BKREF", "457", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(71, 35,"SIREF", "445", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(36, "Balloon, non-protected", "Balloon, non-protected", "null", "BF" , "null" , "BF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(72, 36,"BKREF", "31", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(73, 36,"SIREF", "24", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(37, "Balloon, protected", "Balloon, protected", "null", "BP" , "null" , "BP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(74, 37,"BKREF", "32", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(75, 37,"SIREF", "25", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(38, "Banding", "Banding", "null", "null" , "BDG" , "BDG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(76, 38,"BKREF", "44", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(39, "Bar", "Bar", "null", "BR" , "null" , "BR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(77, 39,"BKREF", "33", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(78, 39,"SIREF", "26", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(40, "Barge", "Barge", "null", "null" , "BRG" , "BRG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(79, 40,"BKREF", "78", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(80, 40,"SIREF", "27", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(41, "Barrel", "Barrel", "null", "BA" , "BBL" , "BA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(81, 41,"BKREF", "34", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(82, 41,"SIREF", "28", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(42, "Barrel, wooden", "Barrel, wooden", "null", "2C" , "null" , "2C" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(83, 42,"BKREF", "35", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(84, 42,"SIREF", "29", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(43, "Barrel, wooden, bung type", "Barrel, wooden, bung type", "null", "QH" , "null" , "QH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(85, 43,"BKREF", "36", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(86, 43,"SIREF", "30", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(44, "Barrel, wooden, removable head", "Barrel, wooden, removable head", "null", "QJ" , "null" , "QJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(87, 44,"BKREF", "37", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(88, 44,"SIREF", "31", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(45, "Bars, in bundle/bunch/truss", "Bars, in bundle/bunch/truss", "null", "BZ" , "null" , "BZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(89, 45,"BKREF", "38", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(90, 45,"SIREF", "32", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(46, "Basin", "Basin", "null", "BM" , "null" , "BM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(91, 46,"BKREF", "39", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(92, 46,"SIREF", "33", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(47, "Basket", "Basket", "null", "BK" , "BSK" , "BK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(93, 47,"BKREF", "40", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(94, 47,"SIREF", "34", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(48, "Basket, with handle, cardboard", "Basket, with handle, cardboard", "null", "HC" , "null" , "HC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(95, 48,"BKREF", "41", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(96, 48,"SIREF", "35", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(49, "Basket, with handle, plastic", "Basket, with handle, plastic", "null", "HA" , "null" , "HA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(97, 49,"BKREF", "42", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(98, 49,"SIREF", "36", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(50, "Basket, with handle, wooden", "Basket, with handle, wooden", "null", "HB" , "null" , "HB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(99, 50,"BKREF", "43", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(100, 50,"SIREF", "37", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(51, "Beam", "Beam", "null", "null" , "BEM" , "BEM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(101, 51,"BKREF", "45", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(102, 51,"SIREF", "38", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(52, "Beef, head", "Beef, head", "null", "null" , "HED" , "HED" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(103, 52,"BKREF", "212", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(104, 52,"SIREF", "198", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(53, "Beef, quarter", "Beef, quarter", "null", "null" , "QTR" , "QTR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(105, 53,"BKREF", "347", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(106, 53,"SIREF", "315", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(54, "Beef, side", "Beef, side", "null", "null" , "SID" , "SID" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(107, 54,"BKREF", "384", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(108, 54,"SIREF", "342", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(55, "Belt", "Belt", "A band use to retain multiple articles together.", "B4" , "BLT" , "B4" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(109, 55,"BKREF", "458", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(110, 55,"BKREF", "46", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(111, 55,"SIREF", "446", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(56, "Bin", "Bin", "null", "BI" , "BIN" , "BI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(112, 56,"BKREF", "47", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(113, 56,"SIREF", "39", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(57, "Bing Chest", "Bing Chest", "null", "null" , "BIC" , "BIC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(114, 57,"BKREF", "48", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(115, 57,"SIREF", "40", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(58, "Block", "Block", "A solid piece of a hard substance, such as granite, having one or more flat sides.", "OK" , "null" , "OK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(116, 58,"BKREF", "447", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(117, 58,"SIREF", "41", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(59, "Board", "Board", "null", "BD" , "null" , "BD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(118, 59,"BKREF", "49", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(119, 59,"SIREF", "42", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(60, "Board, in bundle/bunch/truss", "Board, in bundle/bunch/truss", "null", "BY" , "null" , "BY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(120, 60,"BKREF", "50", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(121, 60,"SIREF", "43", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(61, "Bobbin ", "Bobbin ", "null", "BB" , "BOB" , "BB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(122, 61,"BKREF", "51", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(123, 61,"SIREF", "44", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(62, "Bolt", "Bolt", "null", "BT" , "null" , "BT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(124, 62,"BKREF", "52", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(125, 62,"SIREF", "45", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(63, "Bottle", "Bottle", "A container having a round neck of relatively smaller diameter than the body with an opening that can be fitted with lid; it does not have a handle.", "null" , "BOT" , "BOT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(126, 63,"BKREF", "58", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(127, 63,"SIREF", "46", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(64, "Bottle, gas", "Bottle, gas", "A narrow-necked metal cylinder for retention of liquefied or compressed gas.", "GB" , "null" , "GB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(128, 64,"BKREF", "53", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(129, 64,"SIREF", "47", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(65, "Bottle, non-protected, bulbous", "Bottle, non-protected, bulbous", "A narrow-necked bulb shaped vessel without external protective packing material.", "BS" , "null" , "BS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(130, 65,"BKREF", "54", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(131, 65,"SIREF", "48", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(66, "Bottle, non-protected, cylindrical", "Bottle, non-protected, cylindrical", "A narrow-necked cylindrical shaped vessel without external protective packing material.", "BO" , "null" , "BO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(132, 66,"BKREF", "55", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(133, 66,"SIREF", "49", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(67, "Bottle, protected bulbous", "Bottle, protected bulbous", "A narrow-necked bulb shaped vessel with external protective packing material.", "BV" , "null" , "BV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(134, 67,"BKREF", "56", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(135, 67,"SIREF", "50", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(68, "Bottle, protected cylindrical", "Bottle, protected cylindrical", "A narrow-necked cylindrical shaped vessel with external protective packing material.", "BQ" , "null" , "BQ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(136, 68,"BKREF", "57", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(137, 68,"SIREF", "51", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(69, "Bottlecrate / bottlerack ", "Bottlecrate / bottlerack ", "null", "BC" , "null" , "BC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(138, 69,"BKREF", "59", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(139, 69,"SIREF", "52", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(70, "Box", "Box", "null", "BX" , "BOX" , "BX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(140, 70,"BKREF", "60", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(141, 70,"SIREF", "53", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(71, "Box, aluminium", "Box, aluminium", "null", "4B" , "null" , "4B" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(142, 71,"BKREF", "61", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(143, 71,"SIREF", "54", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(72, "Box, Commonwealth Handling Equipment Pool (CHEP), Eurobox", "Box, CHEP Eurobox", "A box mounted on a pallet base under the control of CHEP.", "DH" , "null" , "DH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(144, 72,"BKREF", "62", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(145, 72,"SIREF", "55", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(73, "Box, fibreboard", "Box, fibreboard", "null", "4G" , "null" , "4G" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(146, 73,"BKREF", "63", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(147, 73,"SIREF", "56", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(74, "Box, for liquids", "Box, for liquids", "null", "BW" , "null" , "BW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(148, 74,"BKREF", "64", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(149, 74,"SIREF", "57", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(75, "Box, natural wood", "Box, natural wood", "null", "4C" , "null" , "4C" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(150, 75,"BKREF", "66", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(151, 75,"SIREF", "58", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(76, "Box, plastic", "Box, plastic", "null", "4H" , "null" , "4H" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(152, 76,"BKREF", "68", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(153, 76,"SIREF", "59", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(77, "Box, plastic, expanded", "Box, plastic, expanded", "null", "QR" , "null" , "QR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(154, 77,"BKREF", "69", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(155, 77,"SIREF", "60", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(78, "Box, plastic, solid", "Box, plastic, solid", "null", "QS" , "null" , "QS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(156, 78,"BKREF", "70", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(157, 78,"SIREF", "61", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(79, "Box, plywood", "Box, plywood", "null", "4D" , "null" , "4D" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(158, 79,"BKREF", "71", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(159, 79,"SIREF", "62", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(80, "Box, reconstituted wood", "Box, reconstituted wood", "null", "4F" , "null" , "4F" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(160, 80,"BKREF", "72", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(161, 80,"SIREF", "63", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(81, "Box, steel", "Box, steel", "null", "4A" , "null" , "4A" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(162, 81,"BKREF", "73", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(163, 81,"SIREF", "64", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(82, "Box, triwall", "Box, triwall", "A sturdy box made of three-ply cardboard", "null" , "TRI" , "TRI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(164, 82,"BKREF", "74", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(165, 82,"SIREF", "369", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(83, "Box, with inner container", "Box, with inner container", "null", "null" , "BXI" , "BXI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(166, 83,"BKREF", "65", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(167, 83,"SIREF", "65", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(84, "Box, wooden, natural wood, ordinary", "Box, wooden, natural wood, ordinary", "null", "QP" , "null" , "QP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(168, 84,"BKREF", "75", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(169, 84,"SIREF", "66", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(85, "Box, wooden, natural wood, with sift proof walls", "Box, natural wood, sift proof walls", "null", "QQ" , "null" , "QQ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(170, 85,"BKREF", "67", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(171, 85,"SIREF", "67", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(86, "Bucket", "Bucket", "null", "BJ" , "BXT" , "BJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(172, 86,"BKREF", "76", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(173, 86,"SIREF", "68", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(87, "Bulk", "Bulk", "null", "null" , "BLK" , "BLK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(174, 87,"BKREF", "85", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(175, 87,"SIREF", "69", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(88, "Bulk, Dry", "Bulk, Dry", "null", "null" , "DBK" , "DBK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(176, 88,"BKREF", "86", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(177, 88,"SIREF", "180", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(89, "Bulk, gas (at 1031 mbar and 15�C)", "Bulk, gas (at 1031 mbar and 15�C)", "null", "VG" , "null" , "VG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(178, 89,"BKREF", "79", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(179, 89,"SIREF", "71", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(90, "Bulk, liquefied gas (at abnormal temperature/pressure)", "Bulk liquified gas, nrml tmp/press", "null", "VQ" , "null" , "VQ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(180, 90,"BKREF", "80", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(181, 90,"SIREF", "72", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(91, "Bulk, liquid", "Bulk, liquid", "null", "VL" , "LBK" , "VL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(182, 91,"BKREF", "81", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(183, 91,"SIREF", "260", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(92, "Bulk, scrap metal", "Bulk, scrap metal", "Loose or unpacked scrap metal transported in bulk form.", "VS" , "null" , "VS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(184, 92,"BKREF", "459", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(185, 92,"SIREF", "447", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(93, "Bulk, solid, fine particles (�powders�)", "Bulk, sld, fine prtcls, powders", "null", "VY" , "null" , "VY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(186, 93,"BKREF", "82", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(187, 93,"SIREF", "73", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(94, "Bulk, solid, granular particles (�grains�)", "Bulk, sld, granular prtcls, grains", "null", "VR" , "null" , "VR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(188, 94,"BKREF", "83", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(189, 94,"SIREF", "74", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(95, "Bulk, solid, large particles (�nodules�)", "Bulk, sld, lg prtcls, nodules", "null", "VO" , "null" , "VO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(190, 95,"BKREF", "84", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(191, 95,"SIREF", "75", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(96, "Bunch", "Bunch", "null", "BH" , "null" , "BH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(192, 96,"BKREF", "87", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(193, 96,"SIREF", "76", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(97, "Bundle", "Bundle", "null", "BE" , "BDL" , "BE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(194, 97,"BKREF", "88", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(195, 97,"SIREF", "77", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(98, "Bundle, wooden", "Bundle, wooden", "Loose or unpacked pieces of wood tied or wrapped together.", "8C" , "null" , "8C" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(196, 98,"BKREF", "460", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(197, 98,"SIREF", "448", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(99, "Butt", "Butt", "null", "BU" , "null" , "BU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(198, 99,"BKREF", "89", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(199, 99,"SIREF", "78", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(100, "Cabinet", "Cabinet", "null", "null" , "CAB" , "CAB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(200, 100,"BKREF", "90", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(201, 100,"SIREF", "79", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(101, "Cage", "Cage", "null", "CG" , "CAG" , "CG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(202, 101,"BKREF", "91", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(203, 101,"SIREF", "80", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(102, "Cage, Commonwealth Handling Equipment Pool  (CHEP)", "Cage, CHEP", "null", "DG" , "null" , "DG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(204, 102,"BKREF", "92", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(205, 102,"SIREF", "81", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(103, "Cage, roll", "Cage, roll", "null", "CW" , "null" , "CW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(206, 103,"BKREF", "93", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(207, 103,"SIREF", "82", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(104, "Can", "Can", "null", "null" , "CAN" , "CAN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(208, 104,"BKREF", "97", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(209, 104,"SIREF", "83", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(105, "Can Case", "Can Case", "null", "null" , "CCS" , "CCS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(210, 105,"BKREF", "98", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(211, 105,"SIREF", "84", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(106, "Can, cylindrical", "Can, cylindrical", "null", "CX" , "null" , "CX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(212, 106,"BKREF", "94", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(213, 106,"SIREF", "86", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(107, "Can, rectangular", "Can, rectangular", "null", "CA" , "null" , "CA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(214, 107,"BKREF", "95", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(215, 107,"SIREF", "87", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(108, "Can, tote", "Can, tote", "A reusable stainless steel container with handles; used for liquid material.", "null" , "TTC" , "TTC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(216, 108,"BKREF", "407", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(217, 108,"SIREF", "360", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(109, "Can, with handle and spout", "Can, with handle and spout", "null", "CD" , "null" , "CD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(218, 109,"BKREF", "96", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(219, 109,"SIREF", "85", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(110, "Canister ", "Canister ", "null", "CI" , "null" , "CI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(220, 110,"BKREF", "99", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(221, 110,"SIREF", "88", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(111, "Canvas", "Canvas", "null", "CZ" , "null" , "CZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(222, 111,"BKREF", "100", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(223, 111,"SIREF", "89", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(112, "Capsule", "Capsule", "null", "AV" , "null" , "AV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(224, 112,"BKREF", "101", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(225, 112,"SIREF", "402", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(113, "Car Load, Rail", "Car Load, Rail", "null", "null" , "CLD" , "CLD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(226, 113,"BKREF", "109", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(227, 113,"SIREF", "90", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(114, "Car, tank", "Car, tank", "null", "null" , "TKR" , "TKR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(228, 114,"BKREF", "398", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(229, 114,"SIREF", "352", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(115, "Carboy", "Carboy", "null", "null" , "CBY" , "CBY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(230, 115,"BKREF", "104", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(231, 115,"SIREF", "91", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(116, "Carboy, non-protected", "Carboy, non-protected", "null", "CO" , "null" , "CO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(232, 116,"BKREF", "102", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(233, 116,"SIREF", "92", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(117, "Carboy, protected", "Carboy, protected", "null", "CP" , "null" , "CP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(234, 117,"BKREF", "103", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(235, 117,"SIREF", "93", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(118, "Card", "Card", "A flat package usually made of fibreboard from/to which product is often hung or attached.", "CM" , "null" , "CM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(236, 118,"BKREF", "105", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(237, 118,"SIREF", "403", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(119, "Carrier", "Carrier", "null", "null" , "CAR" , "CAR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(238, 119,"BKREF", "106", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(239, 119,"SIREF", "94", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(120, "Cart, flatbed", "Cart, flatbed", "Wheeled flat bedded device on which trays or other regular shaped items are packed for transportation purposes.", "FW" , "null" , "FW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(240, 120,"BKREF", "444", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(241, 120,"SIREF", "426", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(121, "Carton", "Carton", "null", "CT" , "CTN" , "CT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(242, 121,"BKREF", "107", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(243, 121,"SIREF", "95", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(122, "Cartridge", "Cartridge", "Package containing a charge such as propelling explosive for firearms or ink toner for a printer.", "CQ" , "null" , "CQ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(244, 122,"BKREF", "108", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(245, 122,"SIREF", "404", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(123, "Case", "Case", "null", "CS" , "CAS" , "CS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(246, 123,"BKREF", "110", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(247, 123,"SIREF", "96", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(124, "Case, car", "Case, car", "A type of portable container designed to store equipment for carriage in an automobile.", "7A" , "null" , "7A" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(248, 124,"BKREF", "461", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(249, 124,"SIREF", "449", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(125, "Case, isothermic", "Case, isothermic", "null", "EI" , "null" , "EI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(250, 125,"BKREF", "111", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(251, 125,"SIREF", "97", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(126, "Case, skeleton", "Case, skeleton", "null", "SK" , "null" , "SK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(252, 126,"BKREF", "112", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(253, 126,"SIREF", "98", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(127, "Case, steel", "Case, steel", "null", "SS" , "null" , "SS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(254, 127,"BKREF", "113", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(255, 127,"SIREF", "412", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(128, "Case, with pallet base", "Case, with pallet base", "null", "ED" , "null" , "ED" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(256, 128,"BKREF", "114", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(257, 128,"SIREF", "99", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(129, "Case, with pallet base, cardboard", "Case, with pallet base, cardboard", "null", "EF" , "null" , "EF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(258, 129,"BKREF", "115", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(259, 129,"SIREF", "100", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(130, "Case, with pallet base, metal", "Case, with pallet base, metal", "null", "EH" , "null" , "EH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(260, 130,"BKREF", "116", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(261, 130,"SIREF", "101", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(131, "Case, with pallet base, plastic", "Case, with pallet base, plastic", "null", "EG" , "null" , "EG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(262, 131,"BKREF", "117", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(263, 131,"SIREF", "102", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(132, "Case, with pallet base, wooden", "Case, with pallet base, wooden", "null", "EE" , "null" , "EE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(264, 132,"BKREF", "118", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(265, 132,"SIREF", "103", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(133, "Case, wooden", "Case, wooden", "A case made of wood for retaining substances or articles.", "7B" , "null" , "7B" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(266, 133,"BKREF", "462", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(267, 133,"SIREF", "450", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(134, "Cask", "Cask", "null", "CK" , "CSK" , "CK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(268, 134,"BKREF", "119", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(269, 134,"SIREF", "104", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(135, "Cheeses", "Cheeses", "null", "null" , "CHE" , "CHE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(270, 135,"BKREF", "121", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(271, 135,"SIREF", "105", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(136, "Chest", "Chest", "null", "CH" , "CHS" , "CH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(272, 136,"BKREF", "120", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(273, 136,"SIREF", "106", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(137, "Churn", "Churn", "null", "CC" , "null" , "CC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(274, 137,"BKREF", "122", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(275, 137,"SIREF", "107", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(138, "Clamshell", "Clamshell", "null", "AI" , "null" , "AI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(276, 138,"BKREF", "123", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(277, 138,"SIREF", "400", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(139, "Coffer", "Coffer", "null", "CF" , "null" , "CF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(278, 139,"BKREF", "130", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(279, 139,"SIREF", "108", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(140, "Coffin", "Coffin", "null", "CJ" , "null" , "CJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(280, 140,"BKREF", "131", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(281, 140,"SIREF", "109", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(141, "Coil", "Coil", "null", "CL" , "COL" , "CL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(282, 141,"BKREF", "132", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(283, 141,"SIREF", "110", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(142, "Composite packaging, glass receptacle", "Cmpst pkg, glass receptacle", "null", "6P" , "null" , "6P" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(284, 142,"BKREF", "150", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(285, 142,"SIREF", "111", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(143, "Composite packaging, glass receptacle in aluminium crate", "Cmpst pkg, glass rec, alum crate", "null", "YR" , "null" , "YR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(286, 143,"BKREF", "134", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(287, 143,"SIREF", "112", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(144, "Composite packaging, glass receptacle in aluminium drum", "Cmpst pkg, glass rec, alum drum", "null", "YQ" , "null" , "YQ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(288, 144,"BKREF", "135", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(289, 144,"SIREF", "113", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(145, "Composite packaging, glass receptacle in expandable plastic pack", "Cmpst pkg, glass rec, expl plstc pk", "null", "YY" , "null" , "YY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(290, 145,"BKREF", "129", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(291, 145,"SIREF", "114", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(146, "Composite packaging, glass receptacle in fibre drum", "Cmpst pkg, glass rec, fibre drum", "null", "YW" , "null" , "YW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(292, 146,"BKREF", "136", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(293, 146,"SIREF", "115", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(147, "Composite packaging, glass receptacle in fibreboard box", "Cmpst pkg, glass rec, fbrbrd box", "null", "YX" , "null" , "YX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(294, 147,"BKREF", "140", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(295, 147,"SIREF", "116", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(148, "Composite packaging, glass receptacle in plywood drum", "Cmpst pkg, glass rec, plywd drum", "null", "YT" , "null" , "YT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(296, 148,"BKREF", "137", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(297, 148,"SIREF", "117", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(149, "Composite packaging, glass receptacle in solid plastic pack", "Cmpst pkg, glass rec, sld plstc pk", "null", "YZ" , "null" , "YZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(298, 149,"BKREF", "124", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(299, 149,"SIREF", "118", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(150, "Composite packaging, glass receptacle in steel crate box", "Cmpst pkg, glass rec, steel crate", "null", "YP" , "null" , "YP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(300, 150,"BKREF", "141", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(301, 150,"SIREF", "119", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(151, "Composite packaging, glass receptacle in steel drum", "Cmpst pkg, glass rec, steel drum", "null", "YN" , "null" , "YN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(302, 151,"BKREF", "138", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(303, 151,"SIREF", "120", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(152, "Composite packaging, glass receptacle in wickerwork hamper", "Cmpst pkg, glass rec, wicker hmpr", "null", "YV" , "null" , "YV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(304, 152,"BKREF", "125", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(305, 152,"SIREF", "121", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(153, "Composite packaging, glass receptacle in wooden box", "Cmpst pkg, glass rec, wood box", "null", "YS" , "null" , "YS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(306, 153,"BKREF", "139", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(307, 153,"SIREF", "122", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(154, "Composite packaging, plastic receptacle", "Cmpst pkg, plastic receptacle", "null", "6H" , "null" , "6H" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(308, 154,"BKREF", "151", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(309, 154,"SIREF", "123", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(155, "Composite packaging, plastic receptacle in aluminium crate", "Cmpst pkg, plstc rec, alum crate", "null", "YD" , "null" , "YD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(310, 155,"BKREF", "128", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(311, 155,"SIREF", "124", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(156, "Composite packaging, plastic receptacle in aluminium drum", "Cmpst pkg, plstc rec, alum drum", "null", "YC" , "null" , "YC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(312, 156,"BKREF", "148", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(313, 156,"SIREF", "125", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(157, "Composite packaging, plastic receptacle in fibre drum", "Cmpst pkg, plstc rec, fibre drum", "null", "YJ" , "null" , "YJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(314, 157,"BKREF", "144", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(315, 157,"SIREF", "126", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(158, "Composite packaging, plastic receptacle in fibreboard box", "Cmpst pkg, plstc rec, fbrbrd box", "null", "YK" , "null" , "YK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(316, 158,"BKREF", "149", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(317, 158,"SIREF", "127", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(159, "Composite packaging, plastic receptacle in plastic drum", "Cmpst pkg, plstc rec, plstc drum", "null", "YL" , "null" , "YL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(318, 159,"BKREF", "142", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(319, 159,"SIREF", "128", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(160, "Composite packaging, plastic receptacle in plywood box", "Cmpst pkg, plstc rec, plywd box", "null", "YH" , "null" , "YH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(320, 160,"BKREF", "145", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(321, 160,"SIREF", "129", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(161, "Composite packaging, plastic receptacle in plywood drum", "Cmpst pkg, plstc rec, plywd drum", "null", "YG" , "null" , "YG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(322, 161,"BKREF", "143", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(323, 161,"SIREF", "130", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(162, "Composite packaging, plastic receptacle in solid plastic box", "Cmpst pkg, plstc rec, sld plstc box", "null", "YM" , "null" , "YM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(324, 162,"BKREF", "126", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(325, 162,"SIREF", "131", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(163, "Composite packaging, plastic receptacle in steel crate box", "Cmpst pkg, plstc rec, steel crate", "null", "YB" , "null" , "YB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(326, 163,"BKREF", "127", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(327, 163,"SIREF", "132", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(164, "Composite packaging, plastic receptacle in steel drum", "Cmpst pkg, plstc rec, steel drum", "null", "YA" , "null" , "YA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(328, 164,"BKREF", "146", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(329, 164,"SIREF", "133", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(165, "Composite packaging, plastic receptacle in wooden box", "Cmpst pkg, plstc rec, wood box", "null", "YF" , "null" , "YF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(330, 165,"BKREF", "147", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(331, 165,"SIREF", "134", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(166, "Cone, Cones", "Cone, Cones", "Container used in the transport of linear material such as yarn.", "AJ" , "CON" , "AJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(332, 166,"BKREF", "152", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(333, 166,"SIREF", "401", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(334, 166,"SIREF", "135", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(167, "Container, bulk cargo", "Container, bulk cargo", "null", "null" , "CBC" , "CBC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(335, 167,"SIREF", "204", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(336, 167,"SIREF", "141", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(168, "Container, commercial highway lift", "Container, commercial highway lift", "null", "null" , "CND" , "CND" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(337, 168,"BKREF", "133", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(338, 168,"SIREF", "138", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(169, "Container, CONEX, container express", "Container, CONEX, container express", "An 8x8x8-foot container used for packaging and shipping military material.", "null" , "CNX" , "CNX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(339, 169,"BKREF", "154", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(340, 169,"SIREF", "136", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(170, "Container, engine", "Container, engine", "null", "null" , "CNE" , "CNE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(341, 170,"BKREF", "198", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(342, 170,"SIREF", "182", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(171, "Container, flexible", "Container, flexible", "A packaging container of flexible construction.", "1F" , "null" , "1F" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(343, 171,"BKREF", "463", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(344, 171,"SIREF", "451", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(172, "Container, gallon", "Container, gallon", "A container with a capacity of one gallon.", "GL" , "null" , "GL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(345, 172,"BKREF", "464", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(346, 172,"SIREF", "452", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(173, "Container, household goods, wood", "Container, household goods, wood", "null", "null" , "CNA" , "CNA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(347, 173,"BKREF", "215", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(348, 173,"SIREF", "201", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(174, "Container, intermediate", "Container, intermediate", "null", "null" , "INT" , "INT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(349, 174,"BKREF", "155", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(175, "Container, MAC-ISO (Military Airlift Container - International Standards Organization) Light Weight 8x8x20 Foot Air", "Military airlift container, MAC-ISO", "An air container conforming to ISO standards.", "null" , "CNB" , "CNB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(350, 175,"BKREF", "286", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(351, 175,"SIREF", "139", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(176, "Container, metal", "Container, metal", "A type of containment box made of metal for retaining substances or articles, not otherwise specified as transport equipment.", "ME" , "null" , "ME" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(352, 176,"BKREF", "465", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(353, 176,"SIREF", "453", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(177, "Container, multiwall,  secured to warehouse pallet", "Container, mwall, fxd to wh pallet", "null", "null" , "CNF" , "CNF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(354, 177,"BKREF", "291", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(355, 177,"SIREF", "273", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(178, "Container, Navy cargo transporter", "Container, Navy cargo transporter", "null", "null" , "CNC" , "CNC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(356, 178,"BKREF", "294", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(357, 178,"SIREF", "140", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(179, "Container, not otherwise specified as transport equipment", "Container, nos as transport equip", "null", "CN" , "CNT" , "CN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(358, 179,"BKREF", "157", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(359, 179,"BKREF", "153", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(360, 179,"SIREF", "483", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(361, 179,"SIREF", "137", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(180, "Container, outer", "Container, outer", "A type of containment box that serves as the outer shipping container, not otherwise specified as transport equipment.", "OU" , "null" , "OU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(362, 180,"BKREF", "466", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(363, 180,"SIREF", "454", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(181, "Core", "Core", "null", "null" , "COR" , "COR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(364, 181,"BKREF", "158", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(365, 181,"SIREF", "142", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(182, "Cover", "Cover", "null", "CV" , "null" , "CV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(366, 182,"BKREF", "160", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(367, 182,"SIREF", "143", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(183, "Cradle", "Cradle", "null", "null" , "CRD" , "CRD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(368, 183,"BKREF", "161", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(369, 183,"SIREF", "144", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(184, "Crate", "Crate", "null", "CR" , "CRT" , "CR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(370, 184,"BKREF", "162", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(371, 184,"SIREF", "145", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(185, "Crate, beer", "Crate, beer", "null", "CB" , "null" , "CB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(372, 185,"BKREF", "163", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(373, 185,"SIREF", "146", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(186, "Crate, bulk, cardboard", "Crate, bulk, cardboard", "null", "DK" , "null" , "DK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(374, 186,"BKREF", "164", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(375, 186,"SIREF", "147", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(187, "Crate, bulk, plastic", "Crate, bulk, plastic", "null", "DL" , "null" , "DL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(376, 187,"BKREF", "165", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(377, 187,"SIREF", "148", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(188, "Crate, bulk, wooden", "Crate, bulk, wooden", "null", "DM" , "null" , "DM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(378, 188,"BKREF", "166", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(379, 188,"SIREF", "149", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(189, "Crate, framed", "Crate, framed", "null", "FD" , "null" , "FD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(380, 189,"BKREF", "167", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(381, 189,"SIREF", "150", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(190, "Crate, fruit", "Crate, fruit", "null", "FC" , "null" , "FC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(382, 190,"BKREF", "168", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(383, 190,"SIREF", "151", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(191, "Crate, metal", "Crate, metal", "Containment box made of metal for retaining substances or articles.", "MA" , "null" , "MA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(384, 191,"BKREF", "467", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(385, 191,"SIREF", "455", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(192, "Crate, milk", "Crate, milk", "null", "MC" , "null" , "MC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(386, 192,"BKREF", "169", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(387, 192,"SIREF", "152", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(193, "Crate, multiple layer, cardboard", "Crate, multiple layer, cardboard", "null", "DC" , "null" , "DC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(388, 193,"BKREF", "170", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(389, 193,"SIREF", "153", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(194, "Crate, multiple layer, plastic", "Crate, multiple layer, plastic", "null", "DA" , "null" , "DA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(390, 194,"BKREF", "171", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(391, 194,"SIREF", "154", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(195, "Crate, multiple layer, wooden", "Crate, multiple layer, wooden", "null", "DB" , "null" , "DB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(392, 195,"BKREF", "172", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(393, 195,"SIREF", "155", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(196, "Crate, shallow", "Crate, shallow", "null", "SC" , "null" , "SC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(394, 196,"BKREF", "173", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(395, 196,"SIREF", "156", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(197, "Crate, wooden", "Crate, wooden", "A receptacle, made of wood, on which goods are retained for ease of mechanical handling during transport and storage.", "8B" , "null" , "8B" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(396, 197,"BKREF", "468", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(397, 197,"SIREF", "456", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(198, "Creel", "Creel", "null", "CE" , "null" , "CE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(398, 198,"BKREF", "175", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(399, 198,"SIREF", "157", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(199, "Cube", "Cube", "A box that has a bladder (poly-formed bladder) inside; it has an opening similar to bottle; the interior bladder is flexible not rigid.", "null" , "CUB" , "CUB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(400, 199,"BKREF", "176", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(401, 199,"SIREF", "158", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(200, "Cup", "Cup", "null", "CU" , "null" , "CUB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(402, 200,"BKREF", "177", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(403, 200,"SIREF", "159", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(201, "Cylinder", "Cylinder", "null", "CY" , "CYL" , "CY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(404, 201,"BKREF", "178", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(405, 201,"SIREF", "160", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(202, "Cylinder, spin", "Cylinder, spin", "null", "null" , "SPI" , "SPI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(406, 202,"BKREF", "179", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(407, 202,"SIREF", "347", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(203, "Demijohn, non-protected", "Demijohn, non-protected", "null", "DJ" , "null" , "DJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(408, 203,"BKREF", "180", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(409, 203,"SIREF", "161", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(204, "Demijohn, protected", "Demijohn, protected", "null", "DP" , "null" , "DP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(410, 204,"BKREF", "181", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(411, 204,"SIREF", "162", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(205, "Dispenser", "Dispenser", "null", "DN" , "null" , "DN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(412, 205,"BKREF", "182", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(413, 205,"SIREF", "163", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(206, "Drum", "Drum", "A large container with a cylindrical shape; top may have removable or sealed top sides may be fiberboard or metal.", "DR" , "DRM" , "DR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(414, 206,"BKREF", "183", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(415, 206,"SIREF", "167", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(207, "Drum, aluminium", "Drum, aluminium", "null", "1B" , "null" , "1B" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(416, 207,"BKREF", "184", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(417, 207,"SIREF", "168", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(208, "Drum, aluminium, non-removable head", "Drum, aluminium, non-removable head", "null", "QC" , "null" , "QC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(418, 208,"BKREF", "185", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(419, 208,"SIREF", "169", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(209, "Drum, aluminium, removable head", "Drum, aluminium, removable head", "null", "QD" , "null" , "QD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(420, 209,"BKREF", "186", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(421, 209,"SIREF", "170", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(210, "Drum, fibre", "Drum, fibre", "null", "1G" , "null" , "1G" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(422, 210,"BKREF", "187", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(423, 210,"SIREF", "171", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(211, "Drum, iron", "Drum, iron", "null", "DI" , "null" , "DI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(424, 211,"BKREF", "188", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(425, 211,"SIREF", "172", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(212, "Drum, plastic", "Drum, plastic", "null", "IH" , "null" , "IH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(426, 212,"BKREF", "189", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(427, 212,"SIREF", "173", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(213, "Drum, plastic, non-removable head", "Drum, plastic, non-removable head", "null", "QF" , "null" , "QF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(428, 213,"BKREF", "190", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(429, 213,"SIREF", "174", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(214, "Drum, plastic, non-removable head, IMDG", "Drum, plstc, non-rmv head, IMDG", "null", "1H1" , "null" , "1H1" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(430, 214,"BKREF", "486", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(431, 214,"SIREF", "478", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(215, "Drum, plastic, removable head", "Drum, plastic, removable head", "null", "QG" , "null" , "QG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(432, 215,"BKREF", "191", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(433, 215,"SIREF", "175", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(216, "Drum, plastic, removable head, IMDG", "Drum, plastic, removable head, IMDG", "null", "1H2" , "null" , "1H2" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(434, 216,"BKREF", "487", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(435, 216,"SIREF", "479", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(217, "Drum, plywood", "Drum, plywood", "null", "1D" , "null" , "1D" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(436, 217,"BKREF", "192", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(437, 217,"SIREF", "176", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(218, "Drum, steel", "Drum, steel", "null", "1A" , "null" , "1A" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(438, 218,"BKREF", "193", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(439, 218,"SIREF", "177", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(219, "Drum, steel, non-removable head", "Drum, steel, non-removable head", "null", "QA" , "null" , "QA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(440, 219,"BKREF", "194", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(441, 219,"SIREF", "178", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(220, "Drum, steel, non-removable head, IMDG", "Drum, steel, non-rmv head, IMDG", "null", "1A1" , "null" , "1A1" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(442, 220,"BKREF", "484", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(443, 220,"SIREF", "476", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(221, "Drum, steel, removable head", "Drum, steel, removable head", "null", "QB" , "null" , "QB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(444, 221,"BKREF", "195", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(445, 221,"SIREF", "179", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(222, "Drum, steel, removable head, IMDG", "Drum, steel, removable head, IMDG", "null", "1A2" , "null" , "1A2" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(446, 222,"BKREF", "485", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(447, 222,"SIREF", "477", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(223, "Drum, wooden", "Drum, wooden", "null", "1W" , "null" , "1W" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(448, 223,"BKREF", "196", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(449, 223,"SIREF", "391", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(224, "Duffle Bag", "Duffle Bag", "null", "null" , "DUF" , "NA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(450, 224,"BKREF", "451", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(451, 224,"SIREF", "181", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(225, "Envelope", "Envelope", "null", "EN" , "ENV" , "EN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(452, 225,"BKREF", "199", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(453, 225,"SIREF", "183", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(226, "Envelope, steel", "Envelope, steel", "null", "SV" , "null" , "SV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(454, 226,"BKREF", "200", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(455, 226,"SIREF", "413", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(227, "Filmpack", "Filmpack", "null", "FP" , "null" , "FP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(456, 227,"BKREF", "201", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(457, 227,"SIREF", "184", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(228, "Firkin", "Firkin", "null", "FI" , "FIR" , "FI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(458, 228,"BKREF", "202", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(459, 228,"SIREF", "185", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(229, "Flask", "Flask", "null", "FL" , "FSK" , "FL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(460, 229,"BKREF", "203", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(461, 229,"SIREF", "186", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(230, "Flexibag", "Flexibag", "A flexible containment bag made of plastic, typically for the transportation bulk non-hazardous cargoes using standard size shipping containers.", "FB" , "null" , "FB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(462, 230,"BKREF", "469", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(463, 230,"SIREF", "457", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(231, "Flexitank", "Flexitank", "A flexible containment tank made of plastic, typically for the transportation bulk non-hazardous cargoes using standard size shipping containers.", "FE" , "null" , "FE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(464, 231,"BKREF", "449", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(465, 231,"SIREF", "432", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(232, "Flo-bin", "Flo-bin", "null", "null" , "FLO" , "FLO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(466, 232,"BKREF", "204", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(467, 232,"SIREF", "187", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(233, "Foodtainer", "Foodtainer", "null", "FT" , "null" , "FT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(468, 233,"BKREF", "205", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(469, 233,"SIREF", "188", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(234, "Footlocker", "Footlocker", "null", "FO" , "null" , "FO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(470, 234,"BKREF", "206", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(471, 234,"SIREF", "189", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(235, "Frame", "Frame", "null", "FR" , "FRM" , "FR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(472, 235,"BKREF", "207", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(473, 235,"SIREF", "191", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(236, "Garments On Hanger", "Garments On Hanger", "null", "null" , "GOH" , "GOH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(474, 236,"BKREF", "208", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(475, 236,"SIREF", "192", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(237, "Girder", "Girder", "null", "GI" , "null" , "GI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(476, 237,"BKREF", "209", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(477, 237,"SIREF", "193", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(238, "Girders, in bundle/bunch/truss", "Girders, in bundle/bunch/truss", "null", "GZ" , "null" , "GZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(478, 238,"BKREF", "210", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(479, 238,"SIREF", "194", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(239, "Hamper", "Hamper", "null", "HR" , "HPR" , "HR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(480, 239,"BKREF", "211", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(481, 239,"SIREF", "197", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(240, "Hanger", "Hanger", "A purpose shaped device with a hook at the top for hanging items from a rail.", "HN" , "null" , "HN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(482, 240,"BKREF", "470", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(483, 240,"SIREF", "459", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(241, "Hogshead", "Hogshead", "null", "HG" , "HGH" , "HG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(484, 241,"BKREF", "213", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(485, 241,"SIREF", "199", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(242, "Ingot", "Ingot", "null", "IN" , "null" , "IN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(486, 242,"BKREF", "239", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(487, 242,"SIREF", "202", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(243, "Ingots, in bundle/bunch/truss", "Ingots, in bundle/bunch/truss", "null", "IZ" , "null" , "IZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(488, 243,"BKREF", "240", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(489, 243,"SIREF", "203", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(244, "Intermediate bulk container", "Intermediate bulk container", "A reusable container made of metal, plastic, textile, wood or composite materials used to facilitate transportation of bulk solids and liquids in manageable volumes.", "WA" , "null" , "WA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(490, 244,"BKREF", "241", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(491, 244,"SIREF", "204", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(245, "Intermediate bulk container, aluminium", "IBC, aluminium", "null", "WD" , "null" , "WD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(492, 245,"BKREF", "242", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(493, 245,"SIREF", "205", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(246, "Intermediate bulk container, aluminium, liquid", "IBC, alum, liquid", "null", "WL" , "null" , "WL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(494, 246,"BKREF", "243", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(495, 246,"SIREF", "206", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(247, "Intermediate bulk container, aluminium, pressurised > 10 kpa", "IBC, alum, prd > 10kpa", "null", "WH" , "null" , "WH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(496, 247,"BKREF", "216", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(497, 247,"SIREF", "207", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(248, "Intermediate bulk container, composite", "IBC, composite", "null", "ZS" , "null" , "ZS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(498, 248,"BKREF", "244", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(499, 248,"SIREF", "419", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(249, "Intermediate bulk container, composite, flexible plastic, liquids", "IBC, composite, flx plstc, liquids", "null", "ZR" , "null" , "ZR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(500, 249,"BKREF", "217", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(501, 249,"SIREF", "208", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(250, "Intermediate bulk container, composite, flexible plastic, pressurised", "IBC, composite, flx plstc, prd", "null", "ZP" , "null" , "ZP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(502, 250,"BKREF", "218", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(503, 250,"SIREF", "209", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(251, "Intermediate bulk container, composite, flexible plastic, solids", "IBC, composite, flx plstc, solids", "null", "ZM" , "null" , "ZM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(504, 251,"BKREF", "219", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(505, 251,"SIREF", "210", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(252, "Intermediate bulk container, composite, rigid plastic, liquids", "IBC, composite, rgd plstc, liquids", "null", "ZQ" , "null" , "ZQ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(506, 252,"BKREF", "221", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(507, 252,"SIREF", "211", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(253, "Intermediate bulk container, composite, rigid plastic, pressurised", "IBC, composite, rgd plstc, prd", "null", "ZN" , "null" , "ZN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(508, 253,"BKREF", "220", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(509, 253,"SIREF", "212", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(254, "Intermediate bulk container, composite, rigid plastic, solids", "IBC, composite, rgd plstc, solids", "null", "ZL" , "null" , "ZL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(510, 254,"BKREF", "222", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(511, 254,"SIREF", "213", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(255, "Intermediate bulk container, fibreboard", "IBC, fibreboard", "null", "ZT" , "null" , "ZT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(512, 255,"BKREF", "245", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(513, 255,"SIREF", "420", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(256, "Intermediate bulk container, flexible", "IBC, flexible", "null", "ZU" , "null" , "ZU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(514, 256,"BKREF", "246", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(515, 256,"SIREF", "421", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(257, "Intermediate bulk container, metal", "IBC, metal", "null", "WF" , "null" , "WF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(516, 257,"BKREF", "247", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(517, 257,"SIREF", "214", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(258, "Intermediate bulk container, metal, liquid", "IBC, metal, liquid", "null", "WM" , "null" , "WM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(518, 258,"BKREF", "248", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(519, 258,"SIREF", "215", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(259, "Intermediate bulk container, metal, other than steel", "IBC, metal, other than steel", "null", "ZV" , "null" , "ZV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(520, 259,"BKREF", "249", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(521, 259,"SIREF", "422", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(260, "Intermediate bulk container, metal, pressure 10 kpa", "IBC, metal, pressure 10 kpa", "null", "WJ" , "null" , "WJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(522, 260,"BKREF", "250", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(523, 260,"SIREF", "216", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(261, "Intermediate bulk container, natural wood", "IBC, natural wood", "null", "ZW" , "null" , "ZW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(524, 261,"BKREF", "251", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(525, 261,"SIREF", "423", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(262, "Intermediate bulk container, natural wood, with inner liner", "IBC, natural wood, inner liner", "null", "WU" , "null" , "WU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(526, 262,"BKREF", "223", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(527, 262,"SIREF", "217", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(263, "Intermediate bulk container, paper, multi-wall", "IBC, paper, mwall", "null", "ZA" , "null" , "ZA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(528, 263,"BKREF", "252", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(529, 263,"SIREF", "218", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(264, "Intermediate bulk container, paper, multi-wall, water resistant", "IBC, paper, mwall, wtr resist", "null", "ZC" , "null" , "ZC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(530, 264,"BKREF", "224", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(531, 264,"SIREF", "219", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(265, "Intermediate bulk container, plastic film", "IBC, plastic film", "null", "WS" , "null" , "WS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(532, 265,"BKREF", "253", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(533, 265,"SIREF", "220", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(266, "Intermediate bulk container, plywood", "IBC, plywood", "null", "ZX" , "null" , "ZX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(534, 266,"BKREF", "254", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(535, 266,"SIREF", "424", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(267, "Intermediate bulk container, plywood, with inner liner", "IBC, plywd, inner liner", "null", "WY" , "null" , "WY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(536, 267,"BKREF", "255", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(537, 267,"SIREF", "221", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(268, "Intermediate bulk container, reconstituted wood", "IBC, reconstituted wood", "null", "ZY" , "null" , "ZY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(538, 268,"BKREF", "256", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(539, 268,"SIREF", "425", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(269, "Intermediate bulk container, reconstituted wood, with inner liner", "IBC, reconst wood, inner liner", "null", "WZ" , "null" , "WZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(540, 269,"BKREF", "225", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(541, 269,"SIREF", "222", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(270, "Intermediate bulk container, rigid plastic", "IBC, rigid plastic", "null", "AA" , "null" , "AA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(542, 270,"BKREF", "257", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(543, 270,"SIREF", "393", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(271, "Intermediate bulk container, rigid plastic, freestanding, liquids", "IBC, rgd plstc, free std, liquids", "null", "ZK" , "null" , "ZK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(544, 271,"BKREF", "227", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(545, 271,"SIREF", "223", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(272, "Intermediate bulk container, rigid plastic, freestanding, pressurised", "IBC, rgd plstc, free std, prd", "null", "ZH" , "null" , "ZH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(546, 272,"BKREF", "235", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(547, 272,"SIREF", "224", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(273, "Intermediate bulk container, rigid plastic, freestanding, solids", "IBC, rgd plstc, free std, solids", "null", "ZF" , "null" , "ZF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(548, 273,"BKREF", "226", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(549, 273,"SIREF", "225", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(274, "Intermediate bulk container, rigid plastic, with structural equipment, liquids", "IBC, rgd plstc, struct eqp, liquids", "null", "ZJ" , "null" , "ZJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(550, 274,"BKREF", "238", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(551, 274,"SIREF", "226", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(275, "Intermediate bulk container, rigid plastic, with structural equipment, pressurised", "IBC, rgd plstc, struct eqp, prd", "null", "ZG" , "null" , "ZG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(552, 275,"BKREF", "236", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(553, 275,"SIREF", "227", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(276, "Intermediate bulk container, rigid plastic, with structural equipment, solids", "IBC, rgd plstc, struct eqp, solids", "null", "ZD" , "null" , "ZD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(554, 276,"BKREF", "237", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(555, 276,"SIREF", "228", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(277, "Intermediate bulk container, steel", "IBC, steel", "null", "WC" , "null" , "WC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(556, 277,"BKREF", "258", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(557, 277,"SIREF", "229", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(278, "Intermediate bulk container, steel, liquid", "IBC, steel, liquid", "null", "WK" , "null" , "WK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(558, 278,"BKREF", "259", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(559, 278,"SIREF", "230", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(279, "Intermediate bulk container, steel, pressurised > 10 kpa", "IBC, steel, prd > 10kpa", "null", "WG" , "null" , "WG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(560, 279,"BKREF", "228", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(561, 279,"SIREF", "231", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(280, "Intermediate bulk container, textile with out coat/liner", "IBC, textile, wout coat, liner", "null", "WT" , "null" , "WT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(562, 280,"BKREF", "229", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(563, 280,"SIREF", "232", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(281, "Intermediate bulk container, textile, coated", "IBC, textile, coated", "null", "WV" , "null" , "WV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(564, 281,"BKREF", "260", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(565, 281,"SIREF", "233", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(282, "Intermediate bulk container, textile, coated and liner", "IBC, textile, coated, liner", "null", "WX" , "null" , "WX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(566, 282,"BKREF", "230", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(567, 282,"SIREF", "234", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(283, "Intermediate bulk container, textile, with liner", "IBC, textile, liner", "null", "WW" , "null" , "WW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(568, 283,"BKREF", "261", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(569, 283,"SIREF", "235", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(284, "Intermediate bulk container, woven plastic, coated", "IBC, woven plstc, coated", "null", "WP" , "null" , "WP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(570, 284,"BKREF", "231", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(571, 284,"SIREF", "236", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(285, "Intermediate bulk container, woven plastic, coated and liner", "IBC, woven plstc, with coat, liner", "null", "WR" , "null" , "WR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(572, 285,"BKREF", "233", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(573, 285,"SIREF", "237", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(286, "Intermediate bulk container, woven plastic, with liner", "IBC, woven plstc, liner", "null", "WQ" , "null" , "WQ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(574, 286,"BKREF", "232", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(575, 286,"SIREF", "238", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(287, "Intermediate bulk container, woven plastic, without coat/liner", "IBC, woven plstc, wout coat, liner", "null", "WN" , "null" , "WN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(576, 287,"BKREF", "234", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(577, 287,"SIREF", "239", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(288, "Intermodal Trailer / Container Load (Rail)", "Intrmdl trlr / Cntr load (rail)", "null", "null" , "TLD" , "TLD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(578, 288,"BKREF", "417", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(579, 288,"SIREF", "240", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(289, "Jar", "Jar", "null", "JR" , "JAR" , "JR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(580, 289,"BKREF", "262", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(581, 289,"SIREF", "241", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(290, "Jerrican, cylindrical", "Jerrican, cylindrical", "null", "JY" , "null" , "JY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(582, 290,"BKREF", "263", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(583, 290,"SIREF", "248", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(291, "Jerrican, plastic", "Jerrican, plastic", "null", "3H" , "null" , "3H" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(584, 291,"BKREF", "264", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(585, 291,"SIREF", "242", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(292, "Jerrican, plastic, non-removable head", "Jerrican, plstc, non-rmv head", "null", "QM" , "null" , "QM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(586, 292,"BKREF", "265", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(587, 292,"SIREF", "243", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(293, "Jerrican, plastic, removable head", "Jerrican, plastic, removable head", "null", "QN" , "null" , "QN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(588, 293,"BKREF", "266", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(589, 293,"SIREF", "244", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(294, "Jerrican, rectangular", "Jerrican, rectangular", "null", "JC" , "null" , "JC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(590, 294,"BKREF", "267", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(591, 294,"SIREF", "249", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(295, "Jerrican, steel", "Jerrican, steel", "null", "3A" , "null" , "3A" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(592, 295,"BKREF", "268", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(593, 295,"SIREF", "245", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(296, "Jerrican, steel, non-removable head", "Jerrican, steel, non-removable head", "null", "QK" , "null" , "QK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(594, 296,"BKREF", "269", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(595, 296,"SIREF", "246", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(297, "Jerrican, steel, non-removable head, IMDG", "Jerrican, steel, non-rmv head, IMDG", "null", "3A1" , "null" , "3A1" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(596, 297,"BKREF", "488", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(597, 297,"SIREF", "480", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(298, "Jerrican, steel, removable head", "Jerrican, steel, removable head", "null", "QL" , "null" , "QL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(598, 298,"BKREF", "270", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(599, 298,"SIREF", "247", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(299, "Jerrican, steel, removable head, IMDG", "Jerrican, steel, rmv head, IMDG", "null", "3H1" , "null" , "3H1" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(600, 299,"BKREF", "489", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(601, 299,"SIREF", "481", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(300, "Jug", "Jug", "A bottle (usually 1/2 gallon or larger) fitted with a handle.", "JG" , "JUG" , "JG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(602, 300,"BKREF", "271", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(603, 300,"SIREF", "250", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(301, "Jutebag", "Jutebag", "null", "JT" , "null" , "JT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(604, 301,"BKREF", "272", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(605, 301,"SIREF", "251", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(302, "Keg", "Keg", "null", "KG" , "KEG" , "KG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(606, 302,"BKREF", "273", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(607, 302,"SIREF", "252", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(303, "Kit", "Kit", "A set of articles or implements used for a specific purpose.", "KI" , "KIT" , "KI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(608, 303,"BKREF", "274", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(609, 303,"SIREF", "253", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(304, "Lifts", "Lifts", "null", "null" , "LIF" , "LIF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(610, 304,"BKREF", "275", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(611, 304,"SIREF", "257", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(305, "Liftvan", "Liftvan", "A wooden or metal container used for packing household goods and personal effects.", "LV" , "LVN" , "LV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(612, 305,"BKREF", "276", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(613, 305,"SIREF", "256", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(306, "Liners", "Liners", "null", "null" , "LNR" , "LNR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(614, 306,"BKREF", "277", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(307, "Log", "Log", "null", "LG" , "LOG" , "LG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(615, 307,"BKREF", "280", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(616, 307,"SIREF", "261", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(308, "Logs, in bundle/bunch/truss", "Logs, in bundle/bunch/truss", "null", "LZ" , "null" , "LZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(617, 308,"BKREF", "281", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(618, 308,"SIREF", "262", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(309, "Loose", "Loose", "null", "null" , "LSE" , "LSE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(619, 309,"BKREF", "279", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(620, 309,"SIREF", "263", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(310, "Lot", "Lot", "null", "LT" , "null" , "LT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(621, 310,"BKREF", "282", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(622, 310,"SIREF", "264", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(311, "Lug", "Lug", "A wooden box for the transportation and storage of fruit or vegetables.", "LU" , "LUG" , "LU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(623, 311,"BKREF", "283", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(624, 311,"SIREF", "265", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(312, "Luggage", "Luggage", "A collection of bags, cases and/or containers which hold personal belongings for a journey.", "LE" , "null" , "LE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(625, 312,"BKREF", "471", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(626, 312,"SIREF", "462", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(313, "Mat", "Mat", "null", "MT" , "null" , "MT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(627, 313,"BKREF", "284", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(628, 313,"SIREF", "266", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(314, "Matchbox ", "Matchbox ", "null", "MX" , "null" , "MX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(629, 314,"BKREF", "285", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(630, 314,"SIREF", "267", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(315, "MILVAN - Military Van", "MILVAN - Military Van", "A 20-foot transportation van that conforms to ISO standards.", "null" , "MLV" , "MLV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(631, 315,"BKREF", "288", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(632, 315,"SIREF", "268", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(316, "MSCVAN - Military Sealift Command Van", "MSCVAN, Military Sealift CMD Van", "A 35-foot transportation van.", "null" , "MSV" , "MSV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(633, 316,"BKREF", "287", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(634, 316,"SIREF", "270", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(317, "Mutually defined", "Mutually defined", "null", "ZZ" , "null" , "ZZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(635, 317,"BKREF", "293", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(636, 317,"SIREF", "274", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(318, "Nest", "Nest", "null", "NS" , "null" , "NS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(637, 318,"BKREF", "295", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(638, 318,"SIREF", "275", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(319, "Net", "Net", "null", "NT" , "null" , "NT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(639, 319,"BKREF", "296", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(640, 319,"SIREF", "276", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(320, "Net, tube, plastic", "Net, tube, plastic", "null", "NU" , "null" , "NU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(641, 320,"BKREF", "297", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(642, 320,"SIREF", "277", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(321, "Net, tube, textile", "Net, tube, textile", "null", "NV" , "null" , "NV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(643, 321,"BKREF", "298", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(644, 321,"SIREF", "278", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(322, "Noil", "Noil", "null", "null" , "NOL" , "NOL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(645, 322,"BKREF", "300", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(646, 322,"SIREF", "279", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(323, "Not available", "Not available", "null", "NA" , "null" , "NA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(647, 323,"BKREF", "299", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(648, 323,"SIREF", "280", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(324, "Octabin", "Octabin", "A standard cardboard container of large dimensions for storing for example vegetables, granules of plastics or other dry products.", "OT" , "null" , "OT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(649, 324,"BKREF", "450", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(650, 324,"SIREF", "433", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(325, "On Hanger or Rack in Boxes", "On Hanger or Rack in Boxes", "null", "null" , "HRB" , "HRB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(651, 325,"BKREF", "301", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(652, 325,"SIREF", "281", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(326, "On Own Wheel", "On Own Wheel", "null", "null" , "WHE" , "WHE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(653, 326,"BKREF", "302", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(654, 326,"SIREF", "282", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(327, "Overwrap", "Overwrap", "A cardboard bottom is put down on a pallet; the bags are stacked in layers; the top of the cardboard slides down over the bags to meet the bottom; if any of the bags tear, the product always stays inside the cardboard.", "null" , "OVW" , "OVW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(655, 327,"BKREF", "303", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(656, 327,"SIREF", "283", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(328, "Pack, mixed type", "Pack, mixed type", "null", "null" , "MXD" , "MXD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(657, 328,"BKREF", "304", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(658, 328,"SIREF", "269", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(329, "Pack, multi-roll", "Pack, multi-roll", "null", "null" , "MRP" , "MRP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(659, 329,"BKREF", "292", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(660, 329,"SIREF", "272", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(330, "Pack, not otherwise specified", "Pack, not otherwise specified", "null", "null" , "PCK" , "PCK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(661, 330,"BKREF", "305", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(662, 330,"SIREF", "292", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(331, "Package", "Package", "Standard packaging unit.", "PK" , "PKG" , "PK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(663, 331,"BKREF", "306", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(664, 331,"SIREF", "284", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(332, "Package, cardboard, with bottle grip-holes", "Package, cardbrd, bottle grip holes", "Packaging material made out of cardboard that facilitates the separation of individual glass or plastic bottles.", "IK" , "null" , "IK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(665, 332,"BKREF", "336", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(666, 332,"SIREF", "406", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(333, "Package, display, cardboard", "Package, display, cardboard", "null", "IB" , "null" , "IB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(667, 333,"BKREF", "307", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(668, 333,"SIREF", "285", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(334, "Package, display, metal", "Package, display, metal", "null", "ID" , "null" , "ID" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(669, 334,"BKREF", "308", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(670, 334,"SIREF", "286", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(335, "Package, display, plastic", "Package, display, plastic", "null", "IC" , "null" , "IC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(671, 335,"BKREF", "309", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(672, 335,"SIREF", "287", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(336, "Package, display, wooden", "Package, display, wooden", "null", "IA" , "null" , "IA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(673, 336,"BKREF", "310", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(674, 336,"SIREF", "288", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(337, "Package, flow", "Package, flow", "A flexible tubular package or skin, possibly transparent, often used for containment of foodstuffs (e.g. salami sausage).", "IF" , "null" , "IF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(675, 337,"BKREF", "311", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(676, 337,"SIREF", "289", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(338, "Package, paper wrapped", "Package, paper wrapped", "null", "IG" , "null" , "IG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(677, 338,"BKREF", "312", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(678, 338,"SIREF", "290", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(339, "Package, show", "Package, show", "null", "IE" , "null" , "IE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(679, 339,"BKREF", "313", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(680, 339,"SIREF", "291", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(340, "Packet", "Packet", "Small package.", "PA" , "null" , "PA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(681, 340,"BKREF", "314", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(682, 340,"SIREF", "293", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(341, "Pail", "Pail", "null", "PL" , "PAL" , "PL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(683, 341,"BKREF", "315", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(684, 341,"SIREF", "294", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(342, "Pallet", "Pallet", "Platform or open-ended box, usually made of wood, on which goods are retained for ease of mechanical handling during transport and storage.", "PX" , "PLT" , "PX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(685, 342,"BKREF", "316", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(686, 342,"SIREF", "295", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(343, "Pallet - 2 Way", "Pallet - 2 Way", "null", "null" , "PAT" , "PAT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(687, 343,"BKREF", "317", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(344, "Pallet - 4 Way", "Pallet - 4 Way", "null", "null" , "PAF" , "PAF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(688, 344,"BKREF", "318", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(345, "Pallet, 100cms * 110cms", "Pallet, 100cms * 110cms", "Standard sized pallet of dimensions 100centimeters by 110 centimeters (cms).", "AH" , "null" , "AH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(689, 345,"BKREF", "319", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(690, 345,"SIREF", "399", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(346, "Pallet, 463L air", "Pallet, 463L air", "null", "null" , "PLL" , "PLL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(347, "Pallet, AS 4068-1993", "Pallet, AS 4068-1993", "Australian standard pallet of dimensions 115.5 centimeters x 116.5 centimeters.", "OD" , "null" , "OD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(691, 347,"BKREF", "472", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(692, 347,"SIREF", "463", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(348, "Pallet, box Combined open-ended box and pallet", "Combined, open ended box, pallet", "null", "PB" , "null" , "PB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(693, 348,"BKREF", "320", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(694, 348,"SIREF", "296", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(349, "Pallet, CHEP 100 cm x 120 cm", "Pallet, CHEP 100 cm x 120 cm", "Commonwealth Handling Equipment Pool (CHEP) standard pallet of dimensions 100 centimeters x 120 centimeters.", "OC" , "null" , "OC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(695, 349,"BKREF", "473", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(696, 349,"SIREF", "464", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(350, "Pallet, CHEP 40 cm x 60 cm", "Pallet, CHEP 40 cm x 60 cm", "Commonwealth Handling Equipment Pool (CHEP) standard pallet of dimensions 40 centimeters x 60 centimeters.", "OA" , "null" , "OA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(697, 350,"BKREF", "474", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(698, 350,"SIREF", "465", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(351, "Pallet, CHEP 80 cm x 120 cm", "Pallet, CHEP 80 cm x 120 cm", "Commonwealth Handling Equipment Pool (CHEP) standard pallet of dimensions 80 centimeters x 120 centimeters.", "OB" , "null" , "OB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(699, 351,"BKREF", "475", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(700, 351,"SIREF", "466", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(352, "Pallet, ISO T11", "Pallet, ISO T11", "ISO standard pallet of dimensions 110 centimeters x 110 centimeters, prevalent in Asia - Pacific region.", "OE" , "null" , "OE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(701, 352,"BKREF", "476", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(702, 352,"SIREF", "467", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(353, "Pallet, modular, collars 80cms * 100cms", "Pallet, mod, clrs 80cms * 100cms", "Standard sized pallet of dimensions 80 centimeters by 100 centimeters (cms).", "PD" , "null" , "PD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(703, 353,"BKREF", "321", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(704, 353,"SIREF", "297", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(354, "Pallet, modular, collars 80cms * 120cms", "Pallet, mod, clrs 80cms * 120cms", "Standard sized pallet of dimensions 80 centimeters by 120 centimeters (cms).", "PE" , "null" , "PE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(705, 354,"BKREF", "322", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(706, 354,"SIREF", "298", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(355, "Pallet, modular, collars 80cms * 60cms", "Pallet, mod, clrs 60cms", "Standard sized pallet of dimensions 80 centimeters by 60 centimeters (cms).", "AF" , "null" , "AF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(707, 355,"BKREF", "323", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(708, 355,"SIREF", "397", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(356, "Pallet, shrinkwrapped", "Pallet, shrinkwrapped", "Pallet load secured with transparent plastic film that has been wrapped around and then shrunk tightly.", "AG" , "null" , "AG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(709, 356,"BKREF", "324", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(710, 356,"SIREF", "398", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(357, "Pallet, triwall", "Pallet, triwall", "A lightweight pallet made from heavy duty corrugated board.", "TW" , "null" , "TW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(711, 357,"BKREF", "477", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(712, 357,"SIREF", "468", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(358, "Pallet, wooden", "Pallet, wooden", "A platform or open-ended box, made of wood, on which goods are retained for ease of mechanical handling during transport and storage.", "8A" , "null" , "8A" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(713, 358,"BKREF", "478", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(714, 358,"SIREF", "469", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(359, "Pan", "Pan", "A shallow, wide, open container, usually of metal.", "P2" , "null" , "P2" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(715, 359,"BKREF", "479", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(716, 359,"SIREF", "470", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(360, "Parcel", "Parcel", "null", "PC" , "null" , "PC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(717, 360,"BKREF", "325", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(718, 360,"SIREF", "299", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(361, "Pen", "Pen", "A small open top enclosure for retaining animals.", "PF" , "null" , "PF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(719, 361,"BKREF", "327", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(720, 361,"SIREF", "409", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(362, "Piece, Pieces", "Piece, Pieces", "null", "PP" , "PCS" , "PP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(721, 362,"BKREF", "328", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(722, 362,"BKREF", "329", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(723, 362,"SIREF", "300", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(724, 362,"SIREF", "471", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(363, "PIMS (Project Packing)", "PIMS (Project Packing)", "null", "null" , "PIR" , "PIR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(725, 363,"BKREF", "330", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(726, 363,"SIREF", "301", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(364, "Pipe", "Pipe", "null", "PI" , "null" , "PI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(727, 364,"BKREF", "331", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(728, 364,"SIREF", "302", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(365, "Pipeline", "Pipeline", "null", "null" , "PLN" , "PLN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(729, 365,"BKREF", "332", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(730, 365,"SIREF", "304", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(366, "Pipes, in bundle/bunch/truss", "Pipes, in bundle/bunch/truss", "null", "PV" , "null" , "PV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(731, 366,"BKREF", "334", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(732, 366,"SIREF", "305", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(367, "Pitcher", "Pitcher", "null", "PH" , "null" , "PH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(733, 367,"BKREF", "335", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(734, 367,"SIREF", "306", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(368, "Plank", "Plank", "null", "PN" , "null" , "PN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(735, 368,"BKREF", "337", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(736, 368,"SIREF", "307", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(369, "Planks, in bundle/bunch/truss", "Planks, in bundle/bunch/truss", "null", "PZ" , "null" , "PZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(737, 369,"BKREF", "338", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(738, 369,"SIREF", "308", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(370, "Plate", "Plate", "null", "PG" , "null" , "PG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(739, 370,"BKREF", "339", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(740, 370,"SIREF", "309", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(371, "Plates, in bundle/bunch/truss", "Plates, in bundle/bunch/truss", "null", "PY" , "null" , "PY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(741, 371,"BKREF", "340", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(742, 371,"SIREF", "310", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(372, "Platform, unspecified weight or dimension", "Platform, unspec wt, dim", "A pallet equivalent shipping platform of unknown dimensions or unknown weight.", "OF" , "PLF" , "OF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(743, 372,"BKREF", "341", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(744, 372,"BKREF", "480", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(745, 372,"SIREF", "311", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(746, 372,"SIREF", "472", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(373, "Pot", "Pot", "null", "PT" , "null" , "PT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(747, 373,"BKREF", "342", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(748, 373,"SIREF", "312", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(374, "Pouch", "Pouch", "null", "PO" , "null" , "PO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(749, 374,"BKREF", "343", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(750, 374,"SIREF", "313", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(375, "Punnet", "Punnet", "null", "PJ" , "null" , "PJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(751, 375,"BKREF", "346", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(752, 375,"SIREF", "410", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(376, "Rack", "Rack", "null", "RK" , "RCK" , "RK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(753, 376,"BKREF", "348", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(754, 376,"SIREF", "316", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(377, "Rack, clothing hanger", "Rack, clothing hanger", "null", "RJ" , "null" , "RJ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(755, 377,"BKREF", "349", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(756, 377,"SIREF", "317", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(378, "Rack, double-length", "Rack, double-length", "null", "null" , "DRK" , "DRK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(757, 378,"BKREF", "350", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(758, 378,"SIREF", "164", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(379, "Rack, half-standard", "Rack, half-standard", "null", "null" , "HRK" , "HRK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(759, 379,"BKREF", "351", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(760, 379,"SIREF", "195", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(380, "Rack, knockdown", "Rack, knockdown", "null", "null" , "KRK" , "KRK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(761, 380,"BKREF", "352", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(762, 380,"SIREF", "254", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(381, "Rack, pipe", "Rack, pipe", "null", "null" , "PRK" , "PRK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(763, 381,"BKREF", "333", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(764, 381,"SIREF", "303", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(382, "Rail, Semiconductor", "Rail, Semiconductor", "null", "null" , "RAL" , "RAL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(765, 382,"BKREF", "353", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(766, 382,"SIREF", "318", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(383, "Receptacle, fibre", "Receptacle, fibre", "Containment vessel made of fibre used for retaining substances or articles.", "AB" , "null" , "AB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(767, 383,"BKREF", "354", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(768, 383,"SIREF", "394", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(384, "Receptacle, glass", "Receptacle, glass", "Containment vessel made of glass for retaining substances or articles.", "GR" , "null" , "GR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(769, 384,"BKREF", "355", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(770, 384,"SIREF", "319", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(385, "Receptacle, metal", "Receptacle, metal", "Containment vessel made of metal for retaining substances or articles.", "MR" , "null" , "MRP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(771, 385,"BKREF", "356", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(772, 385,"SIREF", "320", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(386, "Receptacle, paper", "Receptacle, paper", "Containment vessel made of paper for retaining substances or articles.", "AC" , "null" , "AC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(773, 386,"BKREF", "357", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(774, 386,"SIREF", "395", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(387, "Receptacle, plastic", "Receptacle, plastic", "Containment vessel made of plastic for retaining substances or articles.", "PR" , "null" , "PR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(775, 387,"BKREF", "358", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(776, 387,"SIREF", "321", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(388, "Receptacle, plastic wrapped", "Receptacle, plastic wrapped", "Containment vessel wrapped with plastic for retaining substances or articles.", "MW" , "null" , "MW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(777, 388,"BKREF", "359", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(778, 388,"SIREF", "322", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(389, "Receptacle, wooden", "Receptacle, wooden", "Containment vessel made of wood for retaining substances or articles.", "AD" , "null" , "AD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(779, 389,"BKREF", "360", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(780, 389,"SIREF", "396", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(390, "Rednet", "Rednet", "Containment material made of red mesh netting for retaining articles (e.g. trees).", "RT" , "null" , "RT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(781, 390,"BKREF", "361", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(782, 390,"SIREF", "323", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(391, "Reel", "Reel", "Cylindrical rotatory device with a rim at each end on which materials are wound.", "RL" , "REL" , "RL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(783, 391,"BKREF", "362", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(784, 391,"SIREF", "324", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(392, "Reel, forward", "Reel, forward", "null", "null" , "FWR" , "FWR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(785, 392,"BKREF", "363", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(786, 392,"SIREF", "190", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(393, "Reel, reverse", "Reel, reverse", "null", "null" , "RVR" , "RVR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(787, 393,"BKREF", "364", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(788, 393,"SIREF", "325", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(394, "Ring", "Ring", "null", "RG" , "null" , "RG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(789, 394,"BKREF", "366", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(790, 394,"SIREF", "326", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(395, "Rod", "Rod", "null", "RD" , "null" , "RD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(791, 395,"BKREF", "367", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(792, 395,"SIREF", "327", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(396, "Rods, in bundle/bunch/truss", "Rods, in bundle/bunch/truss", "null", "RZ" , "null" , "RZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(793, 396,"BKREF", "368", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(794, 396,"SIREF", "328", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(397, "Roll", "Roll", "null", "RO" , "ROL" , "RO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(795, 397,"BKREF", "369", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(796, 397,"SIREF", "329", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(398, "Sachet", "Sachet", "null", "SH" , "null" , "SH" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(797, 398,"BKREF", "370", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(798, 398,"SIREF", "330", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(399, "Sack", "Sack", "null", "SA" , "SAK" , "SA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(799, 399,"BKREF", "371", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(800, 399,"SIREF", "331", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(400, "Sack, multi-wall", "Sack, multi-wall", "null", "MS" , "null" , "MS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(801, 400,"BKREF", "372", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(802, 400,"SIREF", "332", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(401, "Sea-chest", "Sea-chest", "null", "SE" , "null" , "SE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(803, 401,"BKREF", "373", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(804, 401,"SIREF", "333", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(402, "SEAVAN - Sea Van", "SEAVAN - Sea Van", "A commercial or military 40-foot transportation container that conforms to ISO standards.", "null" , "SVN" , "SVN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(805, 402,"BKREF", "374", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(806, 402,"SIREF", "334", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(403, "Set", "Set", "null", "SX" , "null" , "SX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(807, 403,"BKREF", "443", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(808, 403,"SIREF", "335", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(404, "Sheet", "Sheet", "null", "ST" , "SHT" , "ST" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(809, 404,"BKREF", "377", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(810, 404,"SIREF", "336", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(405, "Sheet, plastic wrapping", "Sheet, plastic wrapping", "null", "SP" , "null" , "SP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(811, 405,"BKREF", "378", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(812, 405,"SIREF", "337", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(406, "Sheetmetal ", "Sheetmetal ", "null", "SM" , "null" , "SM" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(813, 406,"BKREF", "379", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(814, 406,"SIREF", "338", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(407, "Sheets, in bundle/bunch/truss", "Sheets, in bundle/bunch/truss", "null", "SZ" , "null" , "SZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(815, 407,"BKREF", "380", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(816, 407,"SIREF", "339", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(408, "Shook", "Shook", "null", "null" , "SHK" , "SHK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(817, 408,"BKREF", "383", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(818, 408,"SIREF", "340", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(409, "Shrinkwrapped", "Shrinkwrapped", "Goods retained in a transparent plastic film that has been wrapped around and then shrunk tightly on to the goods.", "SW" , "SRW" , "SW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(819, 409,"BKREF", "381", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(820, 409,"SIREF", "341", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(410, "Skid", "Skid", "A low movable platform or pallet to facilitate the handling and transport of goods.", "SI" , "SKD" , "SI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(821, 410,"BKREF", "385", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(822, 410,"SIREF", "343", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(411, "Skid, double-length", "Skid, double-length", "null", "null" , "DSK" , "DSK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(823, 411,"BKREF", "386", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(824, 411,"SIREF", "165", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(412, "Skid, elevating or lift truck", "Skid, elevating or lift truck", "null", "null" , "SKE" , "SKE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(825, 412,"BKREF", "387", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(826, 412,"SIREF", "344", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(413, "Slab", "Slab", "null", "SB" , "null" , "SB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(827, 413,"BKREF", "388", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(828, 413,"SIREF", "411", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(414, "Sleeve", "Sleeve", "null", "SY" , "SLV" , "SY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(829, 414,"BKREF", "389", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(830, 414,"SIREF", "414", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(831, 414,"SIREF", "345", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(415, "Slipsheet ", "Slipsheet ", "Hard plastic sheeting primarily used as the base on which to stack goods to optimise the space within a container. May be used as an alternative to a palletized packaging.", "SL" , "SLP" , "SL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(832, 415,"BKREF", "390", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(833, 415,"SIREF", "346", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(416, "Spindle", "Spindle", "null", "SD" , "null" , "SD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(834, 416,"BKREF", "391", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(835, 416,"SIREF", "348", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(417, "Spool", "Spool", "A packaging container used in the transport of such items as wire, cable, tape and yarn.", "SO" , "SPL" , "SO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(836, 417,"BKREF", "392", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(837, 417,"SIREF", "349", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(418, "Stretch Wrapped", "Stretch Wrapped", "null", "null" , "STW" , "STW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(838, 418,"BKREF", "393", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(419, "Suitcase ", "Suitcase ", "null", "SU" , "SCS" , "SU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(839, 419,"BKREF", "394", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(840, 419,"SIREF", "350", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(420, "Tablet", "Tablet", "A loose or unpacked article in the form of a bar, block or piece.", "T1" , "null" , "T1" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(841, 420,"BKREF", "481", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(842, 420,"SIREF", "473", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(421, "Tank container, generic", "Tank container, generic", "A specially constructed container for transporting liquids and gases in bulk.", "TG" , "TNK" , "TG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(843, 421,"BKREF", "482", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(844, 421,"BKREF", "395", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(845, 421,"SIREF", "474", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(846, 421,"SIREF", "351", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(422, "Tank, cylindrical", "Tank, cylindrical", "null", "TY" , "null" , "TY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(847, 422,"BKREF", "396", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(848, 422,"SIREF", "354", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(423, "Tank, rectangular", "Tank, rectangular", "null", "TK" , "null" , "TK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(849, 423,"BKREF", "397", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(850, 423,"SIREF", "355", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(424, "Tea-chest", "Tea-chest", "null", "TC" , "null" , "TC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(851, 424,"BKREF", "400", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(852, 424,"SIREF", "356", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(425, "Tierce", "Tierce", "null", "TI" , "TRC" , "TI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(853, 425,"BKREF", "401", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(854, 425,"SIREF", "415", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(855, 425,"SIREF", "357", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(426, "Tin", "Tin", "null", "TN" , "null" , "TN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(856, 426,"BKREF", "402", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(857, 426,"SIREF", "358", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(427, "Tote Bin", "Tote Bin", "null", "null" , "TBN" , "TBN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(858, 427,"BKREF", "403", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(859, 427,"SIREF", "359", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(428, "Tote Bin, double-length", "Tote Bin, double-length", "null", "null" , "DTB" , "DTB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(860, 428,"BKREF", "404", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(861, 428,"SIREF", "166", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(429, "Tote Bin, half-standard", "Tote Bin, half-standard", "null", "null" , "HTB" , "HTB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(862, 429,"BKREF", "405", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(863, 429,"SIREF", "196", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(430, "Tote Bin, knockdown", "Tote Bin, knockdown", "null", "null" , "KTB" , "KTB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(864, 430,"BKREF", "406", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(865, 430,"SIREF", "255", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(431, "Tray", "Tray", "null", "PU" , "TRY" , "PU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(866, 431,"BKREF", "408", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(867, 431,"SIREF", "361", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(432, "Tray, containing horizontally stacked flat items", "Tray, horiz stacked flat items", "Tray containing flat items stacked on top of one another.", "GU" , "null" , "GU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(868, 432,"BKREF", "445", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(869, 432,"SIREF", "427", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(433, "Tray, one layer no cover, cardboard", "Tray, one layer no cover, cardboard", "null", "DV" , "null" , "DV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(870, 433,"BKREF", "409", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(871, 433,"SIREF", "362", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(434, "Tray, one layer no cover, plastic", "Tray, one layer no cover, plastic", "null", "DS" , "null" , "DS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(872, 434,"BKREF", "410", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(873, 434,"SIREF", "363", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(435, "Tray, one layer no cover, polystyrene", "Tray, one layer, no cvr, poly", "null", "DU" , "null" , "DU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(874, 435,"BKREF", "411", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(875, 435,"SIREF", "364", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(436, "Tray, one layer no cover, wooden", "Tray, one layer no cover, wooden", "null", "DT" , "null" , "DT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(876, 436,"BKREF", "412", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(877, 436,"SIREF", "365", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(437, "Tray, plastic wrapped", "Tray, plastic wrapped", "null", "null" , "PWT" , "PWT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(878, 437,"BKREF", "416", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(438, "Tray, rigid, lidded stackable (CEN TS 14482:2002)", "Tray, rigid, lidded, stackable", "Lidded stackable rigid tray compliant with CEN TS 14482:2002.", "IL" , "null" , "IL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(879, 438,"BKREF", "446", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(880, 438,"SIREF", "428", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(439, "Tray, two layers no cover, cardboard", "Tray, two layers, no cvr, cardbrd", "null", "DY" , "null" , "DY" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(881, 439,"BKREF", "413", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(882, 439,"SIREF", "366", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(440, "Tray, two layers no cover, plastic tray", "Tray, two layers, no cvr, plstc", "null", "DW" , "null" , "DW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(883, 440,"BKREF", "414", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(884, 440,"SIREF", "367", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(441, "Tray, two layers no cover, wooden", "Tray, two layers no cover, wooden", "null", "DX" , "null" , "DX" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(885, 441,"BKREF", "415", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(886, 441,"SIREF", "368", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(442, "Truck", "Truck", "null", "null" , "TRU" , "TRU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(887, 442,"BKREF", "418", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(888, 442,"SIREF", "370", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(443, "Truck, hopper", "Truck, hopper", "null", "null" , "HPT" , "HPT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(889, 443,"BKREF", "214", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(890, 443,"SIREF", "200", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(444, "Truck, tank", "Truck, tank", "null", "null" , "TKT" , "TKT" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(891, 444,"BKREF", "399", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(892, 444,"SIREF", "353", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(445, "Trunk, salesman sample", "Trunk, salesman sample", "null", "null" , "TSS" , "TSS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(893, 445,"BKREF", "420", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(894, 445,"SIREF", "373", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(446, "Trunk, trunk and chest", "Trunk, trunk and chest", "null", "TR" , "TRK" , "TR" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(895, 446,"BKREF", "419", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(896, 446,"SIREF", "371", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(897, 446,"SIREF", "372", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(447, "Truss", "Truss", "null", "TS" , "null" , "TS" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(898, 447,"BKREF", "421", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(899, 447,"SIREF", "374", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(448, "Tub", "Tub", "null", "TB" , "TUB" , "TB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(900, 448,"BKREF", "422", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(901, 448,"SIREF", "375", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(449, "Tub, with lid", "Tub, with lid", "null", "TL" , "null" , "TL" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(902, 449,"BKREF", "423", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(903, 449,"SIREF", "416", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(450, "Tube ", "Tube ", "null", "TU" , "TBE" , "TU" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(904, 450,"BKREF", "424", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(905, 450,"SIREF", "376", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(451, "Tube, collapsible", "Tube, collapsible", "null", "TD" , "null" , "TD" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(906, 451,"BKREF", "425", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(907, 451,"SIREF", "378", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(452, "Tube, with nozzle", "Tube, with nozzle", "A tube made of plastic, metal or cardboard fitted with a nozzle, containing a liquid or semi-liquid product, e.g. silicon.", "TV" , "null" , "TV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(908, 452,"BKREF", "426", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(909, 452,"SIREF", "377", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(453, "Tubes, in bundle/bunch/truss", "Tubes, in bundle/bunch/truss", "null", "TZ" , "null" , "TZ" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(910, 453,"BKREF", "427", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(911, 453,"SIREF", "379", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(454, "Tun", "Tun", "null", "TO" , "null" , "TO" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(912, 454,"BKREF", "428", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(913, 454,"SIREF", "380", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(455, "Tyre", "Tyre", "A ring made of rubber and/or metal surrounding a wheel.", "TE" , "null" , "TE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(914, 455,"BKREF", "483", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(915, 455,"SIREF", "475", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(456, "Uncaged", "Uncaged", "null", "UC" , "null" , "UC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(916, 456,"BKREF", "429", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(917, 456,"SIREF", "417", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(457, "Unit", "Unit", "A type of package composed of a single item or object, not otherwise specified as a unit of transport equipment.", "UN" , "UNT" , "UN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(918, 457,"BKREF", "430", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(919, 457,"BKREF", "452", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(920, 457,"SIREF", "381", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(921, 457,"SIREF", "430", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(922, 457,"SIREF", "431", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(458, "Unpacked or unpackaged ", "Unpacked or unpackaged ", "null", "NE" , "UNP" , "NE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(923, 458,"BKREF", "431", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(924, 458,"SIREF", "382", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(459, "Unpacked or unpackaged, multiple units", "Unpacked/packaged, multiple units", "null", "NG" , "null" , "NG" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(925, 459,"BKREF", "432", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(926, 459,"SIREF", "408", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(460, "Unpacked or unpackaged, single unit", "Unpacked or unpackaged, single unit", "null", "NF" , "null" , "NF" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(927, 460,"BKREF", "433", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(928, 460,"SIREF", "407", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(461, "Vacuum-packed", "Vacuum-packed", "null", "VP" , "null" , "VP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(929, 461,"BKREF", "434", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(930, 461,"SIREF", "383", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(462, "Vanpack", "Vanpack", "A type of wooden crate. ", "VK" , "VPK" , "VK" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(931, 462,"BKREF", "435", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(932, 462,"SIREF", "418", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(933, 462,"SIREF", "384", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(463, "Vat", "Vat", "null", "VA" , "null" , "VA" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(934, 463,"BKREF", "436", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(935, 463,"SIREF", "385", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(464, "Vehicle, private", "Vehicle, private", "null", "null" , "POV" , "POV" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(936, 464,"BKREF", "345", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(937, 464,"SIREF", "314", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(465, "Vehicle, Vehicles", "Vehicle, Vehicles", "A self-propelled means of conveyance.", "VN" , "VEH" , "VN" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(938, 465,"BKREF", "448", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(939, 465,"BKREF", "437", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(940, 465,"SIREF", "429", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(941, 465,"SIREF", "386", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(466, "Vehicles, Operating Condition", "Vehicles, Operating Condition", "null", "null" , "VOC " , "VOC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(942, 466,"BKREF", "438", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(467, "Vial", "Vial", "null", "VI" , "null" , "VI" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(943, 467,"BKREF", "439", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(944, 467,"SIREF", "387", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(468, "Wheeled Carrier", "Wheeled Carrier", "null", "null" , "WLC" , "WLC" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(945, 468,"BKREF", "440", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(946, 468,"SIREF", "388", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(469, "Wickerbottle", "Wickerbottle", "null", "WB" , "null" , "WB" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(947, 469,"BKREF", "441", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(948, 469,"SIREF", "389", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(470, "Wrapped", "Wrapped", "null", "null" , "WRP" , "WRP" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(949, 470,"BKREF", "442", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(950, 470,"SIREF", "390", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(471, "Piece, Pieces", "Piece, Pieces", "null", "null" , "PCE" , "PCE" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageType (Id, standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)  
VALUES(472, "Shrinkwrapped", "Shrinkwrapped", "null", "null" , "SHW" , "SHW" , "active", "2018-02-15 10:49:06", "Admin"); 
INSERT INTO PackageTypeXref (Id, packageTypeReferenceId, type, value, lastModifiedDate, lastModifiedBy)  
VALUES(951, 472,"BKREF", "382", "2018-02-15 10:49:06", "Admin"); 

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
