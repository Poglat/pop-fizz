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
#           WARNING: MADE VERY POORLY!! URGENTLY NEEDS A REWRITE !!!           #
################################################################################
import json
import os
import urllib.parse, urllib.request

VERSION = '2.0'
BOTHEADER = {'User-Agent': 'PopFizzDataBot/1.0 (https://github.com/Poglat/pop-fizz) py-urllib'}

QUERYOUT = './out/2-RawQuery.json'
FILTEROUT = './out/3-FilteredQuery.json'

INPUTLIMIT = 50 #https://commons.wikimedia.org/w/api.php

CHANGES = './Changes.json'
VALIDNAMES = './ValidNames.json'

CONTINENTVALUE = {
  'Africa': 0,
  'Antarctica': 1,
  'Asia': 2,
  'Europe': 3,
  'North America': 4,
  'Oceania': 5,
  'South America': 6,
}
CONTINENTVALUE['Insular Oceania'] = CONTINENTVALUE['Oceania']

QUERY = '''
SELECT DISTINCT ?state ?isoCode ?stateLabel ?unMember ?continentLabel ?flag ?codeInUse ?extant
WHERE {
  # Qualification
  ?state wdt:P41 ?flag.
  ?state wdt:P30 ?continent .
  
  # Valid Instances To Be Tested 
  # FAR easier to do a positive search rather than a negative (>6k items)
  # /Some/ relevant items /may/ be missing
  FILTER EXISTS {
    ?state p:P31 ?statement .
    ?statement ps:P31 ?type .
    VALUES ?type {
      wd:Q3624078   # Sovereign State
      wd:Q6256      # Country
      wd:Q3024240   # Historical Country (Largely bloat, needed for Afghanistan)
      wd:Q15239622  # Disputed Territories
      wd:Q161243    # Dependant Territory
      wd:Q26934845  # Integral Overseas Territory
    }
  }
 
  # Data Points
  OPTIONAL { 
    ?state p:P297 ?codeRow .
    ?codeRow ps:P297 ?isoCode . #isoCode
    
    BIND ( NOT EXISTS { # Code NOT in use
      ?codeRow pq:P582 [] .
    } as ?codeInUse )
  }
  
  BIND ( EXISTS { # UN STATUS
    ?state  p:P463  ?member .          
    ?member ps:P463 wd:Q1065 . # United Nations
    
    MINUS { ?member pq:P582 [] . } # Membership that ended
  } as ?unMember )
  
  BIND ( NOT EXISTS { # Dissolved, abolished or demolished
    ?state ?value [] . 
    VALUES ?value {
      p:P576 # Dissolved Abolished or Demolished
      p:P582 # End Time
    }
  } as ?extant )
  
  SERVICE wikibase:label { bd:serviceParam wikibase:language "[AUTO_LANGUAGE],mul,en". }
}
ORDER BY ?isoCode
'''

# notepad 
# /////////////////
# Tasks:
# Download returned general SPARQL query
# Filter using python and handcrafted rules (keep islam rep af, drop yuog)
# Check for repetition
#   if so: blow up the moon
#     * blow up nicely with staged execution
# Download SVGs from commons
# Check for repetition
#   if so: you know the drill
#     (hash, raster hash?)
# Add ValidNames

# **************************
# * Pop Fizz Flag Bot vX.X *
# **************************
# Select Action:
#
# [0] Do All
# [1] Exit
#
# [2] SPARQL Query
# [3] Filter Query
# [4] Download SVGs

def main():
  if not os.path.isdir('./out'):
    os.makedirs('out')

  name = f'* Pop Fizz Flag Bot v{VERSION} *'
  print('*' * len(name), name, '*' * len(name), sep='\n', end='')

  while True:
    print(
      '\nSelect Action',
        '[1] Exit',
        '',
        '[2] SPARQL Query', 
        '[3] Filter Query',
        '[4] Download SVGs',
        sep='\n'
    )
    action = input().strip()

    if not action.isnumeric():
      print('Provide a numbered action')
      continue

    action = int(action)
    match action:
      case 1:
        exit()
      case 2:
        writeSPARQL()
      case 3:
        filterQuery()
      case 4:
        downloadSVGs()
      case __:
        print('Invalid action')


def writeSPARQL():
  url = f'https://query-next.wikidata.org/sparql?query={urllib.parse.quote(QUERY)}'

  req = urllib.request.Request(
    url, headers=BOTHEADER
  )
  f = urllib.request.urlopen(req)
  dataString = (f.read().decode('UTF-8'))

  with open(QUERYOUT, 'w') as f:
    f.write(dataString)


def filterQuery():
  # Normalize JSON
  cleanData = cleanQuery()
  if cleanData is None:
    return

  changes = []
  with open(CHANGES, 'r') as f:
    changes = json.loads(f.read())
  
  changingCountry = []
  for n in changes['change']:
    changingCountry.append(n['item'])
  
  validNames = []
  with open(VALIDNAMES, 'r') as f:
    validNames = json.loads(f.read())

  filteredData = []

  # Remove non valid flags
  for n in cleanData:
    itemId = n['state'].split('/')[-1]

    # Apply manual changes
    if itemId in changingCountry:
      jsonObject = changes['change'][changingCountry.index(itemId)]
      for key in jsonObject:
        if not key in ['item', 'reason']:
          n[key] = jsonObject[key]

    # Remove Invalid Flags
    if (  n['extant'] == 'false' or  # remove historical countries
          itemId in changes['remove'] # remove countries with a manual filter
    ):  
      continue

    if not 'isoCode' in n:
      print('Country code not found, add to', CHANGES)
      print(n)
      exit()

    # Copy only important values
    newFlag = {
      'countryCode': n['isoCode'],
      'displayName': n['stateLabel'],
      'checkNames': [n['stateLabel'].lower()],
      'unMembership': n['unMember'],
      'continent': n['continentLabel'],
      'flag': n['flag'] # removed before writing
    }

    try:
      newFlag['continent'] = CONTINENTVALUE[newFlag['continent']]
    except KeyError:
      print('Unrecognized continent:',newFlag['continent'])
      exit()

    if n['isoCode'] in validNames:
      for name in validNames[n['isoCode']]:
        newFlag['checkNames'].append(name)

    filteredData.append(newFlag)

  # Test for duplicates
  filteredData = removeDuplicates('countryCode', filteredData)
  filteredData = removeDuplicates('flag', filteredData)

  filteredData = sorted(filteredData, key=lambda x: x['countryCode'])

  with open(FILTEROUT, 'w') as f:
    f.write(json.dumps(filteredData, indent=2))

  print(f'Filtered from {len(cleanData)} to {len(filteredData)}')


def cleanQuery():
  if not os.path.exists(QUERYOUT):
    print('Query text not found! Create it by selecting [2]')
    return

  data = []
  queryText = ''
  with open(QUERYOUT, 'r') as f:
    queryText = f.read()
  queryData = json.loads(queryText)['results']['bindings']

  for n in queryData:
    country = {}
    for key in n:
      country[key] = n[key]['value']
    data.append(country)
  
  return data


def removeDuplicates(key, data):
  duplicateTest = {}
  for n in data:
    if n[key] in duplicateTest:
      if duplicateTest[n[key]] == n:
        continue
      else:
        print(f'Duplicate {key} found!')
        print(f'\'{duplicateTest[n[key]]}\'\n\'{n}\'')
        print('Please fix filters and try again by selecting [2]')
        exit()
    else:
      duplicateTest[n[key]] = n
    
  unique = []
  for n in duplicateTest:
    unique.append(duplicateTest[n])
  
  return unique


def downloadSVGs():
  if not os.path.exists(FILTEROUT):
    print('Filtered query not found! Create it by selecting [3]')
    exit()

  baseUrl = 'https://commons.wikimedia.org/w/api.php?action=query&prop=imageinfo&iiprop=extmetadata|url&format=json&titles='

  flagData = []
  with open (FILTEROUT, 'r') as f:
    flagData = json.loads(f.read())

  loopCount = 0
  runningCount = 0
  while True:
    instanceUrl = baseUrl

    for n in range(runningCount, min(runningCount + 50, len(flagData))):
      instanceUrl += 'File:' + flagData[n]['flag'].split('/')[-1] + '|'
      runningCount += 1
      
    if instanceUrl == baseUrl:
      break

    instanceUrl = instanceUrl[:-1] # remove final pipe

    print(instanceUrl)
    print()


if __name__ == '__main__':
  main()

# temp solution:
"""
import datetime
import enum
import json
import time
import urllib.request, urllib.parse

# Maintain order within the query, names can vary
class varIndex(enum.Enum):
  CODE = 0
  NAME = 1
  UN = 2
  CONTINENT = 3
  FLAG = 4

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

  with open('../FlagAttributions.md', 'w') as file:
    file.write( '<!-- SPDX-License-Identifier: CC0-1.0 -->\n' +
                '# Flag Attributions \n' +
                '\n' +
                'This file contains all information relevant to the licensing of the flags used in Pop Fizz.\n' +
                '\n' +
                'Note that flags may have additional restrictions outside of their license.\n' +
                '\n' +
                f'This file was autogenerated via a script executed on {datetime.datetime.now(datetime.timezone.utc)}\n' +
                '\n' +
                'All flag files are left unchanged\n' +
                '\n' +
                'Usage does not imply endorsement\n' +
                '\n' +
                '| name | isoCode | flag license | license url | attribution | source | version |\n' +
                '|---|---|---|---|---|---|---|'
    )

  cleanedData = []
  flag_files = []
  extra_names = {}

  with open ("ValidNames.json", "r") as f:
    extra_names = json.loads(f.read())

  for entity in rawJSON['results']['bindings']:
    item = {}
    for var in range(len(vars)):
      data = entity[vars[var]]['value']

      if var == varIndex.CODE.value:
        item['isoCode'] = data
      
      elif var == varIndex.NAME.value:
        item['displayName'] = data
        item['checkNames'] = [data.lower().replace("-", " ")]

        if item['isoCode'] in extra_names.keys():
          for name in extra_names[item['isoCode']]:
            item['checkNames'].append(name)

      elif var == varIndex.UN.value:
        item['unMembership'] = data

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
        if item['isoCode'] == 'AF': # Match UN recognized state
          data = "https://upload.wikimedia.org/wikipedia/commons/3/3f/dummySpecial:FilePath/Flag_of_Afghanistan_%282004%E2%80%932021%2C_variant%29.svg"
        
        data = data.split("Special:FilePath/")[1]
        flag_files.append(data)
        item['flag'] = data # removed in cleaning duplicates
    
    cleanedData.append(item)
  
  cleanedData = handle_duplicates(cleanedData)

  for n, item in enumerate(cleanedData):
    if n != 0 and n % 10 == 0:
      time.sleep(1)
    
    print('country', item['displayName'])
    get_flag_data(item['flag'],item['isoCode'], item['displayName'])
    del(cleanedData[n]['flag'])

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
      'User-Agent': 'PopFizzDataBot/1.0 (https://github.com/Poglat/pop-fizz) py-urllib'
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


def download(url, path, attempt = 0):
    try:
        req = urllib.request.Request(
            url, 
            headers={
                'User-Agent': 'PopFizzDataBot/1.0 (https://github.com/Poglat/pop-fizz) py-urllib'
            }
        )

        f = urllib.request.urlopen(req)
        dataString = f.read()

        with open(path, 'wb') as file:
            file.write(dataString)

    except urllib.error.HTTPError as err:
        if err.code not in (429, 503): # unknown error not linked to rate
            raise

        if attempt == 5:
            print('failed several times')
            raise

        fallback_delay = 5 << attempt

        retry_after = err.headers.get('Retry-After', str(fallback_delay))

        try: 
            delay = int(retry_after)
            print('Following server request:')

        except ValueError:
            delay = fallback_delay
            print('Following exponential backoff:')

        print(f'waiting {delay} seconds')
        time.sleep(delay)

        download(url, path, attempt + 1)


def get_flag_data(flag, isoCode, name):

    url = 'https://commons.wikimedia.org/w/api.php?action=query&prop=imageinfo&iiprop=extmetadata|url&format=json&titles=File:'
    url += flag

    print(url)

    req = urllib.request.Request(
        url, 
        headers={
            'User-Agent': 'PopFizzDataBot/1.0 (https://github.com/Poglat/pop-fizz) py-urllib'
        }
    )

    f = urllib.request.urlopen(req)
    dataString = f.read()

    rawJSON = json.loads(dataString)

    image_info = list(rawJSON['query']['pages'].values())[0]['imageinfo'][0]
    ext_metadata = image_info['extmetadata']

    flag_license = ext_metadata['LicenseShortName']['value']
    attribution = 'na'
    license_url = 'na'


    if (flag_license in [
      'Public domain', # Inherently compliant
      'CC BY 2.5', # Attribution, Link
      'CC0', # Inherently compliant
      'CC BY-SA 4.0', # Attribution, Link, Sharealike (na)
      'OGL-om 1.0', # Attribution, Source, Prohibited from derogatory action prejudicial to the honour or reputation of the Data provider
    ]):
      download(image_info['url'], 'out/flags/' + isoCode + '.svg')
    
    else:
        print(f'{isoCode} has weird license!')
        print(f'{isoCode} is {flag_license}')
        raise

    
    change_date = ext_metadata['DateTime']['value']

    if ext_metadata['AttributionRequired']['value'] == 'true':
      try:
        attribution = ext_metadata['Attribution']['value']
      except KeyError:
        attribution = ext_metadata['Artist']['value']
        
      attribution = attribution.replace('href="//', 'href="https://')
    
    if flag_license != 'Public domain':
      license_url = ext_metadata['LicenseUrl']['value']

    with open('../FlagAttributions.md', 'a') as file:
      file.write(f'\n| {name} | {isoCode} | {flag_license} | {license_url} | {attribution} | {image_info["descriptionurl"]} | {change_date} |')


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
  """