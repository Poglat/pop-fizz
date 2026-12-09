# SPDX-License-Identifier: CC0-1.0
'''*****************************************************************************
* This file runs several Wikidata queries in order to create the data used in  *
* Pop Fizz.                                                                    *
*                                                                              *
* This version is known to be flawed, many countries are missing, and some are *
* manually excluded to avoid dealing with duplicate codes.                     *
*                                                                              *
* This script will be improved over time to include as many flags as possible, *
* including flags which may not have an ISO code, but are of importance to a   *
* region; no state flags will be intentionally excluded in the final version   *
*                                                                              *
* Currently this script requires manual management of duplicate flags, this is *
* planned to be improved in future                                             *
*****************************************************************************'''

################################################################################
#          WARNING: MADE VERY POORLY!! URGENTLY NEED OF A REWRITE !!!          #
################################################################################

import enum
import json
import sys
import urllib.request, urllib.parse

DATAPATH = 'out/RawData.txt'
JSONPATH = 'out/flag.json'

# Maintain order within the query, names can vary
class varIndex(enum.Enum):
  CODE = 0
  NAME = 1
  UN = 2
  CONTINENT = 3
  FLAG = 4

QUERY = '''
SELECT DISTINCT ?isoCode ?stateLabel ?unMember ?continentLabel ?flag
WHERE {
  # Qualification
  ?state p:P297 ?codeRow .
  ?state wdt:P41 ?flag.
  #?flag 
  
  # Data Points
  ?codeRow ps:P297 ?isoCode .
  ?state wdt:P30 ?continent .
  
  BIND ( EXISTS { # UN STATUS
    ?state  p:P463  ?member .          
    ?member ps:P463 wd:Q1065 . # United Nations
    
    MINUS { ?member pq:P582 ?x . } # Membership that ended
  } as ?unMember )
  
  # Filters
  FILTER ( 
    ?state != wd:Q35 &&      # Denmark vs Kingdom of Denmark DK duplicate
    ?state != wd:Q40362 &&   # SADR vs West Sahara EH duplicate
    ?state != wd:Q55         # Netherlands vs Kingdom of Netherlands NL duplicate
  )
  MINUS { ?codeRow pq:P582 [] .}  # Code no longer in use
  MINUS { ?state p:P576 [] . }    # Dissolved, abolished or demolished
  
  SERVICE wikibase:label { bd:serviceParam wikibase:language "[AUTO_LANGUAGE],mul,en". }
}
ORDER BY ?isoCode
'''

CONTINENTVALUE = {
  'Africa': 0,
  'Asia': 1,
  'Europe': 2,
  'North America': 3,
  'Oceania': 4,
  'South America': 5,
  'Antarctica': 6,

  'Insular Oceania': 4
}

def main():
  rawData = read_data_request()

  rawJSON = json.loads(rawData)
  vars = rawJSON['head']['vars']

  cleanedData = []
  flag_files = []
  for entity in rawJSON['results']['bindings']:
    item = {}
    for var in range(len(vars)):
      data = entity[vars[var]]['value']

      if var == varIndex.CODE.value:
        item['isoCode'] = data
      
      elif var == varIndex.NAME.value:
        item['displayName'] = data
        item['checkNames'] = [data.lower()]

      elif var == varIndex.UN.value:
        item['unMembership'] = int(data == 'true')

      elif var == varIndex.CONTINENT.value:
        try:
          i = CONTINENTVALUE[data]
        
        except KeyError: # Handle known non standard continents
          if ( data == 'Eurasia' and 
               entity[vars[varIndex.CODE.value]]['value'] == 'RU'):

            i = CONTINENTVALUE['Europe']

          else:
            print("Unrecognized continent country pair!")
            print("Erroneous continent:", data)
            exit()
        
        item['continent'] = i

      elif var == varIndex.FLAG.value:
        data = data.split("Special:FilePath/")[1]
        flag_files.append(data)
        item['flag'] = data # removed in cleaning duplicates
    
    cleanedData.append(item)
  
  cleanedData = handle_duplicates(cleanedData)
  cleanedJSON = json.dumps(cleanedData, indent=2)

  with open(JSONPATH, 'w') as f:
    f.write(cleanedJSON)
  
  print('JSON written to')


def write_data_request():
  url = urllib.parse.quote(QUERY)
  url = f'https://query-next.wikidata.org/sparql?query={url}'

  req = urllib.request.Request(
    url, 
    headers={
      'User-Agent': 'PopFizzDataBot/0.0 (https://github.com/Poglat/pop-fizz) py-urllib'
    }
  )

  f = urllib.request.urlopen(req)
  dataString = (f.read().decode('UTF-8'))

  with open(DATAPATH, 'w') as f:
    f.write(dataString)


def read_data_request():
  try: 
    with open(DATAPATH, 'r') as f:
      return f.read()

  except FileNotFoundError:
    print('Data file not found, add load as an argument')
    print(f'example usage: python3 {sys.argv[0]} load')
    exit()


def handle_duplicates(in_list):
  print(in_list[0])
  out_list = []

  # filter by flag
  print('looking for repeat flags...')
  testing_dictionary = {}

  for country in in_list:

    if not country['flag'] in testing_dictionary:
      testing_dictionary[country['flag']] = [country]
    
    else:
      testing_dictionary[country['flag']].append(country)
  
  in_list = []

  for objectSet in testing_dictionary.values():
    if len(objectSet) == 1:
      in_list.append(objectSet[0])

    else:
      in_list.append(open_select_dialogue(objectSet))
  
  # filter by country code
  print('Looking for repeat ISO codes...')
  testing_dictionary = {}

  for country in in_list:

    if not country['isoCode'] in testing_dictionary:
      testing_dictionary[country['isoCode']] = [country]
    
    else:
      testing_dictionary[country['isoCode']].append(country)
  

  for objectSet in testing_dictionary.values():
    if len(objectSet) == 1:
      out_list.append(objectSet[0])

    else:
      out_list.append(open_select_dialogue(objectSet))

  return out_list


def open_select_dialogue(target_set):
  print('Duplicates have been found and listed here')
  print('Enter the index of the one you\'d like to keep')

  option_count = 0
  for n, data in enumerate(target_set):
    print(f'{n + 1}.')
    for d in data:
      if d == 'continent':
        print(d, list(CONTINENTVALUE)[data[d]])
      else:
        print(d, data[d])
      option_count += 1
    
    print()


  index = -1
  while True:
    index = input('index? ').strip()
    if index.isnumeric() and int(index) in range(option_count + 1):
      break

    print(n)

  return target_set[int(index) - 1]

if __name__ == '__main__':
  # Avoid querying every time while testing
  error_text = f'''
{sys.argv[0]} doesn't need any arguments
example usage: python3 {sys.argv[0]}

If you need to load the data for the first time, or reload after a change to the query, add 'load' as an argument
example usage: python3 {sys.argv[0]} load
  '''
  if len(sys.argv) > 2:
    print('Too many arguments.')
    print(error_text)
    exit()

  if len(sys.argv) == 2:
    if sys.argv[1] == 'load':
      print('You only need to load if you have no data, or if the query has been changed')
      print('Avoiding unnecessary loading allows for faster, more polite testing')
      write_data_request()
    
    else: 
      print(f'Unrecognized argument: \'{sys.argv[1]}\'')
      print(error_text)
      exit()

  main()