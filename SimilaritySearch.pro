% Name: Kiara Saahfon
% Student Number: 300290520
% Name: Emily Cheng
% Student Number: 300299745

% To run program:
% From the repo, must isolate Part 4 - Prolog folder from being a nested folder to work
% similarity_search('imagefilename', S).
% Eg. similarity_search('q00.jpg.txt', S).

% dataset(DirectoryName)
% this is where the image dataset is located
dataset(D) :-
    %working_directory(CurrentDir, CurrentDir),
    %atom_concat(CurrentDir, 'Part 4 - Prolog/imageDataset2_15_20/', D).
    D = './imageDataset2_15_20/'.
    
% directory_textfiles(DirectoryName, ListOfTextfiles)
% produces the list of text files in a directory
directory_textfiles(D,Textfiles):- 
    directory_files(D,Files), 
    include(isTextFile, Files, Textfiles).

isTextFile(Filename):-
    string_concat(_, '.txt', Filename).

% read_hist_file(Filename,ListOfNumbers)
% reads a histogram file and produces a list of numbers (bin values)
read_hist_file(Filename, Numbers):- 
    dataset(D),
    atom_concat(D, Filename, Filepath),
    open(Filepath, read, Stream),
    read_line_to_string(Stream,_),
    read_line_to_string(Stream,String), 
    close(Stream),
	atomic_list_concat(List, ' ', String),
    atoms_numbers(List,Numbers).
								   
% similarity_search(QueryFile,SimilarImageList) 1
% returns the list of images similar to the query image
% similar images are specified as (ImageName, SimilarityScore)
% predicat dataset/1 provides the location of the image set
similarity_search(QueryFile, SimilarList) :- 
    dataset(D), 
    directory_textfiles(D, TxtFiles),
    similarity_search(QueryFile, D, TxtFiles, SimilarList).
											
% similarity_search(QueryFile, DatasetDirectory, HistoFileList, SimilarImageList)
similarity_search(QueryFile, DatasetDirectory, DatasetFiles, Best):- 
    read_hist_file(QueryFile, QueryHisto), 
    compare_histograms(QueryHisto, DatasetDirectory, DatasetFiles, Scores), 
    sort(2,@>,Scores,Sorted), take(Sorted,5,Best).

% compare_histograms(QueryHisto,DatasetDirectory,DatasetFiles,Scores)
% compares a query histogram with a list of histogram files 
compare_histograms(_, _, [], []).
compare_histograms(QueryHisto, DatasetDirectory, [File|DatasetFiles], [(File, Score)|Scores]) :-
    atomic_list_concat([DatasetDirectory, '/', File], Path),
    read_hist_file(File, DatasetHisto),
    histogram_sum(QueryHisto, QueryTotal),
    histogram_sum(DatasetHisto, DSTotal),
    histogram_normalization(QueryHisto, QueryNormHist, QueryTotal),
    histogram_normalization(DatasetHisto, DSNormHist, DSTotal),
    histogram_intersection(QueryNormHist, DSNormHist, Score),
    compare_histograms(QueryHisto, DatasetDirectory, DatasetFiles, Scores).

% histogram_intersection(Histogram1, Histogram2, Score)
% compute the intersection similarity score between two histograms
% Score is between 0.0 and 1.0 (1.0 for identical histograms)
histogram_intersection([], [], 0.0).
histogram_intersection([X|H1], [Y|H2], S) :-
    X >= Y,
    !,
    histogram_intersection(H1, H2, NewSum),
    S is NewSum + Y.
histogram_intersection([X|H1], [Y|H2], S) :-
    Y > X,
    histogram_intersection(H1, H2, NewSum),
    S is NewSum + X.

% histogram_normalization(Histogram, newHistogram, Total)
% normalizes the histogram by taking each member and dividing by the sum
% returns the histogram with decimal values how much that pixel covers the area
histogram_normalization([], [], _).
histogram_normalization([X|Histogram], [NewX|NewHistogram], Total) :-
    histogram_normalization(Histogram, NewHistogram, Total),
    NewX is X / Total.

% histogram_sum(histogram, sum)
% adds the total number of pixels in a histogram
% returns the total number of pixels
histogram_sum([], 0).
histogram_sum([X|Histogram], Sum) :-
    histogram_sum(Histogram, NewSum),
    Sum is NewSum + X.

% take(List,K,KList)
% extracts the K first items in a list
take(Src,N,L) :- 
    findall(E, (nth1(I,Src,E), I =< N), L).

% atoms_numbers(ListOfAtoms,ListOfNumbers)
% converts a list of atoms into a list of numbers
atoms_numbers([],[]).
atoms_numbers([X|L],[Y|T]):- 
    atom_number(X,Y), 
    atoms_numbers(L,T).
atoms_numbers([X|L],T):- 
    \+atom_number(X,_), 
    atoms_numbers(L,T).