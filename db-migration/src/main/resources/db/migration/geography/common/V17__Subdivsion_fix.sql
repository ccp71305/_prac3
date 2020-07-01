update Subdivision set standardName = substring(standardName,2) where standardName like '	%';

update Subdivision set standardName = trim(standardName) where standardName like ' %';

update Subdivision set standardName = trim(standardName) where standardName like '% ';
