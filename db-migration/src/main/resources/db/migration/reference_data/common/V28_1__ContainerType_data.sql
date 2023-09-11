INSERT INTO Network.ContainerType (typeCode, groupCode, typeCategory , description , shortDescription , oogFlag, listHeight, height, listLength, length, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory , statusCode, lastModifiedDate, lastModifiedBy)
SELECT 'VINN' , 'VINN' , 'Not Controlled', 'Vehicle Identification Number', 'Vehicle Identification Number', false , 'N/A' , null, 'N/A' , null , 'N/A' , null , false , '0' , false , 'Vehicle Identification Number', 'Active' , '2022-12-19 16:59:38', 'Admin'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 
    FROM Network.ContainerType 
    WHERE typeCode = 'VINN' AND groupCode = 'VINN'
);
